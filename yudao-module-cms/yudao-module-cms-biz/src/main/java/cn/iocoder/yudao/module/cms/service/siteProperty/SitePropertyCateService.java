package cn.iocoder.yudao.module.cms.service.siteProperty;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.SitePropertyCateDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 站点属性分类 Service 接口
 *
 * @author Lilia
 */
public interface SitePropertyCateService {

    /**
     * 创建站点属性分类
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSitePropertyCate(@Valid SitePropertyCateSaveReqVO createReqVO);

    /**
     * 更新站点属性分类
     *
     * @param updateReqVO 更新信息
     */
    void updateSitePropertyCate(@Valid SitePropertyCateSaveReqVO updateReqVO);

    /**
     * 删除站点属性分类
     *
     * @param id 编号
     */
    void deleteSitePropertyCate(Long id);

    /**
     * 获得站点属性分类
     *
     * @param id 编号
     * @return 站点属性分类
     */
    SitePropertyCateDO getSitePropertyCate(Long id);

    /**
     * 获得站点属性分类列表
     *
     * @param siteId 站点ID
     * @return 站点属性分类分页
     */
    List<SitePropertyCateDO> getSitePropertyCateList(Long siteId);
}