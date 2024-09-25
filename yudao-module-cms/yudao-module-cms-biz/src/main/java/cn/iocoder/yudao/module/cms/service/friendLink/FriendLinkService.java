package cn.iocoder.yudao.module.cms.service.friendLink;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.friendLink.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.friendLink.FriendLinkDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 网站友链配置 Service 接口
 *
 * @author 叶福东
 */
public interface FriendLinkService {

    /**
     * 创建网站友链配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFriendLink(@Valid FriendLinkSaveReqVO createReqVO);

    /**
     * 更新网站友链配置
     *
     * @param updateReqVO 更新信息
     */
    void updateFriendLink(@Valid FriendLinkSaveReqVO updateReqVO);

    /**
     * 删除网站友链配置
     *
     * @param id 编号
     */
    void deleteFriendLink(Long id);

    /**
     * 获得网站友链配置
     *
     * @param id 编号
     * @return 网站友链配置
     */
    FriendLinkDO getFriendLink(Long id);

    /**
     * 获得网站友链配置分页
     *
     * @param pageReqVO 分页查询
     * @return 网站友链配置分页
     */
    PageResult<FriendLinkDO> getFriendLinkPage(FriendLinkPageReqVO pageReqVO);

}