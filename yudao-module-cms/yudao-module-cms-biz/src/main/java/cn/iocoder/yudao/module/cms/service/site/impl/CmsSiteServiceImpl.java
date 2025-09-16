package cn.iocoder.yudao.module.cms.service.site.impl;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.redis.CmsSiteDAO;
import cn.iocoder.yudao.module.cms.listener.event.*;
import cn.iocoder.yudao.module.cms.mq.producer.CmsElasticProducer;
import cn.iocoder.yudao.module.cms.service.BtApiService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_AppId;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_AppName;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_SiteUrl;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableSiteDeleteBackupProperty;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.site.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.site.CmsSiteMapper;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 网站管理 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class CmsSiteServiceImpl implements CmsSiteService {

    private final CmsSiteMapper siteMapper;

    private final CmsSiteDAO siteDAO;

    private final Map<String, CmsPublishPipeProp> publishPipeProps;

    private final AsyncTaskManager asyncTaskManager;

    private final ApplicationContext applicationContext;

    private final BtApiService btApiService;

    private final CmsElasticProducer elasticProducer;

    @Override
    public Long createSite(CmsSiteSaveReqVO reqVO) {
        checkSiteUnique(reqVO.getName(), reqVO.getPath(), 0L);

        String siteRoot = SiteUtils.getSiteResourceRoot(reqVO.getPath());
        if(new File(siteRoot).exists()){
            throw exception(SITE_PATH_EXISTS);
        }
        // 创建站点目录
        FileExUtils.mkdirs(siteRoot);
        // 插入
        CmsSiteDO site = BeanUtils.toBean(reqVO, CmsSiteDO.class);
        site.setId(IdUtils.getSnowflakeId());
        if (StringUtils.isNotBlank(site.getResourceUrl())) {
            site.setResourceUrl(StringUtils.appendIfMissing(site.getResourceUrl(), "/"));
        }
        siteMapper.insert(site);
        elasticProducer.sendAfterSiteAddMessage(site.getId());
        clearCache(site.getId());
        // 返回
        return site.getId();
    }

    private void checkSiteUnique(String name, String path, Long siteId) {
        Long count = siteMapper.selectCount(new LambdaQueryWrapper<CmsSiteDO>()
                .and(q -> q
                        .eq(CmsSiteDO::getName, name)
                        .or()
                        .eq(CmsSiteDO::getPath, path))
                .ne(IdUtils.validate(siteId), CmsSiteDO::getId, siteId));

       if(count > 0){
           throw exception(SITE_NAME_OR_PATH_EXISTS);
       }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSite(CmsSiteSaveReqVO reqVO) {
        // 校验存在
        checkSiteUnique(reqVO.getName(), reqVO.getPath(), reqVO.getId());
        CmsSiteDO site = this.getSite(reqVO.getId());
        BeanUtils.copyProperties(reqVO, site);
        // 补全 resourceUrl 的 '/'
        if (StringUtils.isNotBlank(site.getResourceUrl())) {
            site.setResourceUrl(StringUtils.appendIfMissing(site.getResourceUrl(), "/"));
        }
        // 清理发布通道数据非法字段
        reqVO.getPublishPipeData().forEach(prop -> {
            prop.getProps().entrySet().removeIf(e -> !publishPipeProps.containsKey(CmsPublishPipeProp.BEAN_PREFIX + e.getKey()));
        });
        // 整理发布通道属性
        Map<String, Map<String, Object>> publishPipePropsMap = reqVO.getPublishPipeData()
                .stream()
                .collect(Collectors.toMap(CmsPublishPipePropVO::getCode, CmsPublishPipePropVO::getProps));


        for (Map.Entry<String, Map<String, Object>> entry : publishPipePropsMap.entrySet()) {
            String key = entry.getKey();
            Map<String, Object> props = entry.getValue();

            String url = PublishPipeProp_SiteUrl.getValue(key, publishPipePropsMap);
            if (StringUtils.isBlank(url)) {
                continue;
            }

            String appName = SiteUtils.getDomain(url);
            Long appId = PublishPipeProp_AppId.getValue(key, publishPipePropsMap);
            String oldAppName = PublishPipeProp_AppName.getValue(key, publishPipePropsMap);

            appId = handleBtSiteSync(appName, oldAppName, appId, site, key);

            // 更新回 props
            props.put("appName", appName);
            props.put("appId", appId);
        }
        site.setPublishPipeProps(publishPipePropsMap);
        // 发布保存事件
        this.applicationContext.publishEvent(new AfterSiteSaveEvent(this, site, reqVO));
        // 更新
        siteMapper.updateById(site);
        clearCache(site.getId());
    }

    /**
     * 同步宝塔站点信息
     */
    private Long handleBtSiteSync(String appName, String oldAppName, Long appId, CmsSiteDO site, String pipeCode) {
        if (StringUtils.isBlank(appName)) {
            return appId;
        }
        try {
            if (IdUtils.validate(appId)) {
                // 添加新域名
                if (!appName.equals(oldAppName)) {
                    List<BaoTaDTO.Domain> domains = btApiService.listDomain(appId);
                    if(domains.size() == 1){
                        String name = domains.get(0).getName();
                        btApiService.addDomain(oldAppName, appId, appName);
                        btApiService.deleteDomain(oldAppName, appId, name);
                    }
                    if(domains.size() > 1){
                        for (BaoTaDTO.Domain domain : domains) {
                            if(domain.getName().equals(oldAppName)){
                                btApiService.deleteDomain(oldAppName, appId, oldAppName);
                            }
                        }
                        btApiService.addDomain(oldAppName, appId, appName);
                    }
                }
            } else {
                String siteRoot = SiteUtils.getSiteRoot(site, pipeCode);
                // 无appId，直接创建
                appId = btApiService.addSite(appName, siteRoot, site.getName());
                if(appId != null){
                    this.applicationContext.publishEvent(new AfterWebAddEvent(this, appId, appName, siteRoot, site.getId(), pipeCode));
                }
            }
        } catch (Exception e) {
            throw exception(SITE_ADD_ERROR, "同步服务器站点失败: " + e.getMessage());
        }
        return appId;
    }






    @Override
    public void deleteSite(Long id) {
        // 校验存在
        validateSiteExists(id);
        AsyncTask task = new AsyncTask() {
            @Override
            public void run0() throws Exception {
                removeSite(id);
            }
        };
        task.setTaskId("DeleteSite_" + id);
        asyncTaskManager.execute(task);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeSite(Long siteId) {
        CmsSiteDO site = getSite(siteId);

        applicationContext.publishEvent(new BeforeSiteDeleteEvent(this, site));

        AsyncTaskManager.setTaskMessage("正在删除站点数据");

        siteMapper.deleteById(siteId);
        clearCache(siteId);

        if (EnableSiteDeleteBackupProperty.getValue(site.getConfigProps())) {
            // 备份站点资源目录
            String siteRoot = SiteUtils.getSiteResourceRoot(site);
            String bakDir = CmsConfig.getResourceRoot() + site.getPath() + "_bak_"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            File siteRootFile = new File(siteRoot);
            if (siteRootFile.exists()) {
                try {
                    FileUtils.moveDirectory(siteRootFile, new File(bakDir));
                } catch (IOException e) {
                    log.error("Move directory {} to {} failed.", siteRoot, bakDir);
                }
            }
        }

        applicationContext.publishEvent(new AfterSiteDeleteEvent(this, site));
        elasticProducer.sendAfterSiteDeleteMessage(site.getId());
    }


    private void validateSiteExists(Long id) {
        if (siteMapper.selectById(id) == null) {
            throw exception(SITE_NOT_EXISTS);
        }
    }

    @Override
    public CmsSiteDO getSite(Long id) {
        CmsSiteDO siteDO =  siteDAO.get(id);
        if(Objects.isNull(siteDO)){
            throw exception(SITE_NOT_EXISTS);
        }
        return siteDO;
    }

    @Override
    public PageResult<CmsSiteDO> getSitePage(CmsSitePageReqVO pageReqVO) {
        return siteMapper.selectPage(pageReqVO);
    }

    @Override
    public CmsSiteDO getCurrentSite(Long siteId) {
        CmsSiteDO site = null;
        if (IdUtils.validate(siteId)) {
            site = getSite(siteId);
        }
        // 无当前站点或当前站点无权限则取数据库查找一条有权限的站点数据作为当前站点
        if (Objects.isNull(site)) {
            site = siteMapper.selectOne(new LambdaQueryWrapper<CmsSiteDO>().last("limit 1"));
        }
        if(Objects.isNull(site)){
            throw exception(SITE_NOT_EXISTS);
        }
        return site;
    }

    @Override
    public void updateById(CmsSiteDO site) {
        siteMapper.updateById(site);
    }

    @Override
    public void updateSiteExtend(Long siteId, Map<String, String> configs) {
        CmsSiteDO site = getSite(siteId);
        ConfigPropertyUtils.filterConfigProps(configs, site.getConfigProps(), CmsPropertyService.UseType.Site);
        site.setConfigProps(configs);
        siteMapper.updateById(site);
        clearCache(siteId);
    }

    @Override
    public PageResult<CmsSiteDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapper<CmsSiteDO> query) {
        return siteMapper.selectPage(pageParam, query);
    }

    @Override
    public void saveSiteDefaultTemplate(SiteDefaultTemplateDTO reqVO) {
        CmsSiteDO site = this.getSite(reqVO.getSiteId());
        List<CmsPublishPipePropVO> publishPipeProps = reqVO.getPublishPipeProps();
        for (CmsPublishPipePropVO ppp : publishPipeProps) {
            Map<String, Object> sitePublishPipeProps = site.getPublishPipeProps(ppp.getCode());
            sitePublishPipeProps.putAll(ppp.getProps());
        }
        this.updateById(site);

        clearCache(site.getId());
    }

    @Override
    public List<CmsSiteDO> getSiteList() {
        return siteMapper.selectList();
    }

    @Override
    public void clearCache(Long id) {
        siteDAO.delete(id);
    }


}