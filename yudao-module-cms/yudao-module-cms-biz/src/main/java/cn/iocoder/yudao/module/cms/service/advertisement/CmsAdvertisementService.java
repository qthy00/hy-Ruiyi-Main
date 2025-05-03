package cn.iocoder.yudao.module.cms.service.advertisement;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 广告 Service 接口
 *
 * @author Lilia
 */
public interface CmsAdvertisementService {

    /**
     * 创建广告
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createAdvertisement(@Valid CmsAdvertisementSaveReqVO createReqVO);
    void createAdvertisement(@Valid CmsAdvertisementDO createReqVO);

    /**
     * 更新广告
     *
     * @param updateReqVO 更新信息
     */
    void updateAdvertisement(@Valid CmsAdvertisementSaveReqVO updateReqVO);

    /**
     * 删除广告
     *
     * @param id 编号
     */
    void deleteAdvertisement(Long id);
    void removeByAdSpaceId(Long adSpaceId);
    /**
     * 获得广告
     *
     * @param id 编号
     * @return 广告
     */
    CmsAdvertisementDO getAdvertisement(Long id);

    /**
     * 获得广告分页
     *
     * @param pageReqVO 分页查询
     * @return 广告分页
     */
    PageResult<CmsAdvertisementDO> getAdvertisementPage(CmsAdvertisementPageReqVO pageReqVO);


    /**
     * 广告类型列表
     *
     * @return 广告类型实例列表
     */
    List<IAdvertisementType> getAdvertisementTypeList();

    void updateAdvertisementStatus(Long id, Integer status);

    /**
     * 获取广告类型
     *
     * @param typeId 广告类型唯一标识
     * @return 广告类型实例
     */
    IAdvertisementType getAdvertisementType(String typeId);

    PageResult<CmsAdvertisementDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapperX<CmsAdvertisementDO> query);
    /**
     * 获取广告点击统计地址
     *
     * @param ad 广告数据
     * @param publishPipeCode 发布通道编码
     * @return 广告点击统计地址
     */
    String getAdvertisementStatLink(CmsAdvertisementDO ad, String publishPipeCode);

    List<CmsAdvertisementDO> selectListBySiteId(Long siteId);

    void beforeSiteDelete(CmsSiteDO site);
    /**
     * 广告<ID, NAME>缓存集合
     *
     * @return Map
     */
    Map<String, String> getAdvertisementMap();

    /**
     * 获取广告跳转地址
     *
     * @param siteId
     * @param advertisementId
     * @return
     */
    String getRedirectUrlByAdId(Long siteId, Long advertisementId);
}