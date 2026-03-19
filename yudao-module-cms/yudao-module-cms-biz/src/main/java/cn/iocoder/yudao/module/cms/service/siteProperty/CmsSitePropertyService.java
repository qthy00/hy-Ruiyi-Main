package cn.iocoder.yudao.module.cms.service.siteProperty;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 站点自定义属性 Service 接口
 *
 * @author Lilia
 */
public interface CmsSitePropertyService {

    /**
     * 创建站点自定义属性
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSiteProperty(@Valid CmsSitePropertySaveReqVO createReqVO);
    void createSiteProperty(@Valid CmsSitePropertyDO createReqVO);

    /**
     * 更新站点自定义属性
     *
     * @param updateReqVO 更新信息
     */
    void updateSiteProperty(@Valid CmsSitePropertySaveReqVO updateReqVO);

    /**
     * 删除站点自定义属性
     *
     * @param ids 编号
     */
    void deleteSiteProperty(List<Long> ids);

    /**
     * 获得站点自定义属性
     *
     * @param id 编号
     * @return 站点自定义属性
     */
    CmsSitePropertyDO getSiteProperty(Long id);

    /**
     * 获得站点自定义属性分页
     *
     * @param pageReqVO 分页查询
     * @return 站点自定义属性分页
     */
    PageResult<CmsSitePropertyDO> getSitePropertyPage(CmsSitePropertyPageReqVO pageReqVO);

    PageResult<CmsSitePropertyDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapperX<CmsSitePropertyDO> query);

    List<CmsSitePropertyDO> selectListBySiteId(Long siteId);

    Long selectCountBySiteId(Long siteId);

    void deleteByQuery(LambdaQueryWrapper<CmsSitePropertyDO> query);
}