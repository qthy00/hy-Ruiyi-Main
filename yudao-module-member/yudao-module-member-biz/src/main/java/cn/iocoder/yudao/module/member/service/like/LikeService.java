package cn.iocoder.yudao.module.member.service.like;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.LikeDO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import java.util.List;

/**
 * 用户点赞表 Service 接口
 *
 * @author Lilia
 */
public interface LikeService {

    /**
     * 创建用户点赞表
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createLike(@Valid LikeSaveReqVO createReqVO);

    /**
     * 更新用户点赞表
     *
     * @param updateReqVO 更新信息
     */
    void updateLike(@Valid LikeSaveReqVO updateReqVO);

    /**
     * 删除用户点赞表
     *
     * @param id 编号
     */
    void deleteLike(Long id);

    /**
     * 获得用户点赞表
     *
     * @param id 编号
     * @return 用户点赞表
     */
    LikeDO getLike(Long id);

    /**
     * 获得用户点赞表分页
     *
     * @param pageReqVO 分页查询
     * @return 用户点赞表分页
     */
    PageResult<LikeDO> getLikePage(LikePageReqVO pageReqVO);

    void deleteLikeByDataId(Long dataId, Integer type, Long loginUserId);

    Boolean getLikeStatus(Long dataId, Long type, Long loginUserId);

    List<LikeDO> getLikeStatusByUserId(List<Integer> type, Long userId);

    List<LikeDO> getMemberLikes(Long memberId, String dataType, Integer limit, Long offset);
}