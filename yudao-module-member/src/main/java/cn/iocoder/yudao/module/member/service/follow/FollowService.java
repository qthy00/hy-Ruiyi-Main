package cn.iocoder.yudao.module.member.service.follow;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.member.dal.dataobject.follow.FollowDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * 用户关注表 Service 接口
 *
 * @author Lilia
 */
public interface FollowService {

    /**
     * 创建用户关注表
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFollow(@Valid FollowSaveReqVO createReqVO);

    /**
     * 更新用户关注表
     *
     * @param updateReqVO 更新信息
     */
    void updateFollow(@Valid FollowSaveReqVO updateReqVO);

    /**
     * 删除用户关注表
     *
     * @param id 编号
     */
    void deleteFollow(Long id);

    /**
     * 获得用户关注表
     *
     * @param id 编号
     * @return 用户关注表
     */
    FollowDO getFollow(Long id);

    /**
     * 获得用户关注表分页
     *
     * @param pageReqVO 分页查询
     * @return 用户关注表分页
     */
    PageResult<FollowDO> getFollowPage(FollowPageReqVO pageReqVO);

    Map<String, List<?>> getFollowByUerId(Long loginUserId);

    PageResult<FollowDO> selectPageByQuery(PageParam pageParam, LambdaQueryWrapperX<FollowDO> wrapper);
}