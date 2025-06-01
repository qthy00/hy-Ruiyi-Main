package cn.iocoder.yudao.module.member.service.like;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.MemberLikeDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * 用户点赞表 Service 接口
 *
 * @author Lilia
 */
public interface MemberLikeService {

    /**
     * 创建用户点赞表
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createLike(@Valid LikeSaveReqVO createReqVO);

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
    MemberLikeDO getLike(Long id);

    /**
     * 获得用户点赞表分页
     *
     * @param pageReqVO 分页查询
     * @return 用户点赞表分页
     */
    PageResult<MemberLikeDO> getLikePage(LikePageReqVO pageReqVO);

    void deleteLikeByDataId(Long dataId, Integer type, Long loginUserId);

    Boolean getLikeStatus(Long dataId, Long type, Long loginUserId);

    List<MemberLikeDO> getLikeStatusByUserId(List<Integer> type, Long userId);

    List<MemberLikeDO> getMemberLikes(Long memberId, String dataType, Integer limit, Long offset);

    /**
     * 增加/减少/撤销 点赞数
     *
     * @param dataType 数据类型
     * @param dataId 数据编号
     */
    void handleLikeOrDislike(String dataType, Long dataId, Integer voteType, Long memberId);

    List<MemberLikeDO> getLikeListByCurrentUser(Long userId, String code, List<Long> commentIds);

    Map<Long, Integer> getUserLikeStatusMap(Long userId, String code, List<Long> commentIds);
}