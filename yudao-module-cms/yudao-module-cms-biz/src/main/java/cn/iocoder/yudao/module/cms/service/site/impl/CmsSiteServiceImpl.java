package cn.iocoder.yudao.module.cms.service.site.impl;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.redis.CmsSiteDAO;
import cn.iocoder.yudao.module.cms.listener.event.AfterSiteAddEvent;
import cn.iocoder.yudao.module.cms.listener.event.AfterSiteDeleteEvent;
import cn.iocoder.yudao.module.cms.listener.event.AfterSiteSaveEvent;
import cn.iocoder.yudao.module.cms.listener.event.BeforeSiteDeleteEvent;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
        if (StringUtils.isNotBlank(site.getResourceUrl())) {
            site.setResourceUrl(StringUtils.appendIfMissing(site.getResourceUrl(), "/"));
        }
        siteMapper.insert(site);
        siteDAO.delete(site.getId());
        this.applicationContext.publishEvent(new AfterSiteAddEvent(this, site, reqVO));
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
        CmsSiteDO site = BeanUtils.toBean(reqVO, CmsSiteDO.class);
        if (StringUtils.isNotBlank(site.getResourceUrl())) {
            site.setResourceUrl(StringUtils.appendIfMissing(site.getResourceUrl(), "/"));
        }
        // 发布通道数据处理
        reqVO.getPublishPipeData().forEach(prop -> {
            prop.getProps().entrySet().removeIf(e -> !publishPipeProps.containsKey(CmsPublishPipeProp.BEAN_PREFIX + e.getKey()));
        });
        Map<String, Map<String, Object>> publishPipeProps = reqVO.getPublishPipeData().stream()
                .collect(Collectors.toMap(CmsPublishPipePropVO::getCode, CmsPublishPipePropVO::getProps));
        site.setPublishPipeProps(publishPipeProps);
        // 更新
        siteMapper.updateById(site);
        siteDAO.delete(site.getId());
        this.applicationContext.publishEvent(new AfterSiteSaveEvent(this, site, reqVO));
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
        siteDAO.delete(siteId);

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
    }


    private void validateSiteExists(Long id) {
        if (siteMapper.selectById(id) == null) {
            throw exception(SITE_NOT_EXISTS);
        }
    }

    @Override
    public CmsSiteDO getSite(Long id) {
        CmsSiteDO siteDO = siteMapper.selectById(id);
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
        siteDAO.delete(siteId);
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

        siteDAO.delete(site.getId());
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