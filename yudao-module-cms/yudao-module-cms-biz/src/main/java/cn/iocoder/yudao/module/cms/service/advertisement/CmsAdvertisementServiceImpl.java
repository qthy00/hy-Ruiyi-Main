package cn.iocoder.yudao.module.cms.service.advertisement;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.redis.AdMonitoredDAO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.AdSpacePageWidgetType;
import cn.iocoder.yudao.module.cms.service.property.impl.SiteApiUrlProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsAdvertisementMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 广告 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
public class CmsAdvertisementServiceImpl implements CmsAdvertisementService {

    @Resource
    private CmsAdvertisementMapper advertisementMapper;

    @Resource
    private CmsPageWidgetService pageWidgetService;

    @Resource
    private CmsSiteService siteService;

    @Resource
    private Map<String, IAdvertisementType> advertisementTypes;

    @Resource
    private AdMonitoredDAO adMonitoredDAO;

    @Resource
    private  AsyncTaskManager asyncTaskManager;

    @Override
    public Long createAdvertisement(CmsAdvertisementSaveReqVO createReqVO) {
        CmsPageWidgetDO pageWidget = pageWidgetService.getPageWidget(createReqVO.getAdSpaceId());
        // 插入
        CmsAdvertisementDO advertisement = BeanUtils.toBean(createReqVO, CmsAdvertisementDO.class);
        advertisement.setSiteId(pageWidget.getSiteId());
        advertisement.setStatus(CommonStatusEnum.ENABLE.getStatus());
        advertisementMapper.insert(advertisement);

        updateCache(advertisement);
        // 返回
        return advertisement.getId();
    }

    private void updateCache(CmsAdvertisementDO advertisement) {
        this.adMonitoredDAO.setName(advertisement.getId(), advertisement.getName());
        this.adMonitoredDAO.setUrl(advertisement.getSiteId(), advertisement.getId(), advertisement.getRedirectUrl());
    }

    @Override
    public void createAdvertisement(CmsAdvertisementDO createReqVO) {
        advertisementMapper.insert(createReqVO);
    }

    @Override
    public void updateAdvertisement(CmsAdvertisementSaveReqVO updateReqVO) {
        // 校验存在
        validateAdvertisementExists(updateReqVO.getId());
        // 更新
        CmsAdvertisementDO updateObj = BeanUtils.toBean(updateReqVO, CmsAdvertisementDO.class);
        advertisementMapper.updateById(updateObj);
        updateCache(updateObj);
    }

    @Override
    public void deleteAdvertisement(Long id) {
        // 校验存在
        CmsAdvertisementDO advertisement = getAdvertisement(id);
        // 删除
        advertisementMapper.deleteById(id);
        adMonitoredDAO.deleteName();
        adMonitoredDAO.deleteUrl(advertisement.getSiteId(), id);
    }



    @Override
    public void removeByAdSpaceId(Long adSpaceId) {
        advertisementMapper.delete(CmsAdvertisementDO::getAdSpaceId, adSpaceId);
    }

    private void validateAdvertisementExists(Long id) {
        if (advertisementMapper.selectById(id) == null) {
            throw exception(ADVERTISEMENT_NOT_EXISTS);
        }
    }



    @Override
    public CmsAdvertisementDO getAdvertisement(Long id) {
        CmsAdvertisementDO advertisementDO = advertisementMapper.selectById(id);
        if(advertisementDO == null){
            throw exception(ADVERTISEMENT_NOT_EXISTS);
        }
        return advertisementDO;
    }

    @Override
    public PageResult<CmsAdvertisementDO> getAdvertisementPage(CmsAdvertisementPageReqVO pageReqVO) {
        return advertisementMapper.selectPage(pageReqVO);
    }

    @Override
    public List<IAdvertisementType> getAdvertisementTypeList() {
        return advertisementTypes.values().stream().toList();
    }

    @Override
    public void updateAdvertisementStatus(Long id, Integer status) {
        // 校验存在
        validateAdvertisementExists(id);
        // 更新状态
        advertisementMapper.updateById(new CmsAdvertisementDO().setId(id).setStatus(status));
        // 重新发布
        if(status == 1){
            CmsAdvertisementDO ad = getAdvertisement(id);
            asyncTaskManager.execute(() -> {
                CmsPageWidgetDO pageWidget = pageWidgetService.getPageWidget(ad.getAdSpaceId());
                IPageWidgetType pwt = pageWidgetService.getPageWidgetType(AdSpacePageWidgetType.ID);
                IPageWidget pw = pwt.loadPageWidget(pageWidget);
                pw.publish();
            });
        }
    }

    @Override
    public IAdvertisementType getAdvertisementType(String typeId) {
        return advertisementTypes.get(IAdvertisementType.BEAN_NAME_PREFIX + typeId);
    }

    @Override
    public PageResult<CmsAdvertisementDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapperX<CmsAdvertisementDO> query) {
        return advertisementMapper.selectPage(pageParam, query);
    }

    @Override
    public String getAdvertisementStatLink(CmsAdvertisementDO ad, String publishPipeCode) {
        CmsSiteDO site = siteService.getSite(ad.getSiteId());
        String apiUrl = SiteApiUrlProperty.getValue(site, publishPipeCode);
        return apiUrl + "api/adv/redirect?sid=" + ad.getSiteId() + "&aid=" + ad.getId();
    }

    @Override
    public List<CmsAdvertisementDO> selectListBySiteId(Long siteId) {
        return advertisementMapper.selectList(CmsAdvertisementDO::getSiteId, siteId);
    }

    @Override
    public void beforeSiteDelete(CmsSiteDO site) {
        Long siteId = site.getId();
        int pageSize = 500;
        // 删除广告数据
        try {
            long total = this.advertisementMapper.selectCount(CmsAdvertisementDO::getSiteId, siteId);
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除广告数据：" + (i * pageSize) + "/" + total);
                this.advertisementMapper.delete(new LambdaQueryWrapper<CmsAdvertisementDO>()
                        .eq(CmsAdvertisementDO::getSiteId, siteId)
                        .last("limit " + pageSize));
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除广告数据错误：" + e.getMessage());
            log.error("Delete advertisements failed on site[{}] delete.", site.getId(), e);
        }
    }

    @Override
    public Map<String, String> getAdvertisementMap() {
        return adMonitoredDAO.getName();
    }

    @Override
    public String getRedirectUrlByAdId(Long siteId, Long advertisementId) {
        return adMonitoredDAO.getUrl(siteId, advertisementId);
    }



}