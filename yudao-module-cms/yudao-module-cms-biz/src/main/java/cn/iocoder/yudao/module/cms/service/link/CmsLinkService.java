package cn.iocoder.yudao.module.cms.service.link;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.link.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 网站友链配置 Service 接口
 *
 * @author Lilia
 */
public interface CmsLinkService {

    /**
     * 创建网站友链配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createLink(@Valid CmsLinkSaveReqVO createReqVO);
    void createLink(CmsLinkDO createReqVO);
    /**
     * 更新网站友链配置
     *
     * @param updateReqVO 更新信息
     */
    void updateLink(@Valid CmsLinkSaveReqVO updateReqVO);

    /**
     * 删除网站友链配置
     *
     * @param ids 编号
     */
    void deleteLink(List<Long> ids);

    /**
     * 获得网站友链配置
     *
     * @param id 编号
     * @return 网站友链配置
     */
    CmsLinkDO getLink(Long id);

    /**
     * 获得网站友链配置分页
     *
     * @param pageReqVO 分页查询
     * @return 网站友链配置分页
     */
    PageResult<CmsLinkDO> getLinkPage(CmsLinkPageReqVO pageReqVO);

    List<CmsLinkDO> getListBySiteId(Long siteId);
}