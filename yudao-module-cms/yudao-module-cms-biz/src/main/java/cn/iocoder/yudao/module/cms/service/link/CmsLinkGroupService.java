package cn.iocoder.yudao.module.cms.service.link;

import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.link.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkGroupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 友链分组 Service 接口
 *
 * @author Lilia
 */
public interface CmsLinkGroupService {

    /**
     * 创建友链分组
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createLinkGroup(@Valid CmsLinkGroupSaveReqVO createReqVO);
    void createLinkGroup(CmsLinkGroupDO createReqVO);
    /**
     * 更新友链分组
     *
     * @param updateReqVO 更新信息
     */
    void updateLinkGroup(@Valid CmsLinkGroupSaveReqVO updateReqVO);

    /**
     * 删除友链分组
     *
     * @param ids 编号
     */
    void deleteLinkGroup(List<Long> ids);

    /**
     * 获得友链分组
     *
     * @param id 编号
     * @return 友链分组
     */
    CmsLinkGroupDO getLinkGroup(Long id);

    /**
     * 获得友链分组分页
     *
     * @param pageReqVO 分页查询
     * @return 友链分组分页
     */
    PageResult<CmsLinkGroupDO> getLinkGroupPage(CmsLinkGroupPageReqVO pageReqVO);

    PageResult<CmsLinkGroupDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapper<CmsLinkGroupDO> query);

    List<CmsLinkGroupDO> getListBySiteId(Long siteId);
}