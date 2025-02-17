package cn.iocoder.yudao.module.cms.service.resource;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * CMS资源 Service 接口
 *
 * @author Lilia
 */
public interface CmsResourceService {

    /**
     * 创建CMS资源
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createResource(@Valid CmsResourceSaveReqVO createReqVO);

    /**
     * 更新CMS资源
     *
     * @param updateReqVO 更新信息
     */
    void updateResource(@Valid CmsResourceSaveReqVO updateReqVO);

    /**
     * 删除CMS资源
     *
     * @param id 编号
     */
    void deleteResource(Long id);

    /**
     * 获得CMS资源
     *
     * @param id 编号
     * @return CMS资源
     */
    CmsResourceDO getResource(Long id);

    /**
     * 获得CMS资源分页
     *
     * @param pageReqVO 分页查询
     * @return CMS资源分页
     */
    PageResult<CmsResourceDO> getResourcePage(CmsResourcePageReqVO pageReqVO);

}