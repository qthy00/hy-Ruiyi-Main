package cn.iocoder.yudao.module.bbs.dal.mysql.post;

import java.util.*;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.controller.app.post.vo.AppForumPostPageReqVO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.post.ForumPostDO;
import cn.iocoder.yudao.module.bbs.enums.ForumStatusEnum;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.bbs.controller.admin.post.vo.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 论坛帖子 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ForumPostMapper extends BaseMapperX<ForumPostDO> {

    default PageResult<ForumPostDO> selectPage(ForumPostPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ForumPostDO>()
                .eqIfPresent(ForumPostDO::getUid, reqVO.getUid())
                .eqIfPresent(ForumPostDO::getVoteId, reqVO.getVoteId())
                .eqIfPresent(ForumPostDO::getTopicId, reqVO.getTopicId())
                .eqIfPresent(ForumPostDO::getAllow, reqVO.getAllow())
                .eqIfPresent(ForumPostDO::getEssence, reqVO.getEssence())
                .eqIfPresent(ForumPostDO::getTop, reqVO.getTop())
                .eqIfPresent(ForumPostDO::getType, reqVO.getType())
                .eqIfPresent(ForumPostDO::getCommentCount, reqVO.getCommentCount())
                .eqIfPresent(ForumPostDO::getViewCount, reqVO.getViewCount())
                .eqIfPresent(ForumPostDO::getTitle, reqVO.getTitle())
                .eqIfPresent(ForumPostDO::getContent, reqVO.getContent())
                .eqIfPresent(ForumPostDO::getIp, reqVO.getIp())
                .eqIfPresent(ForumPostDO::getStaff, reqVO.getStaff())
                .eqIfPresent(ForumPostDO::getMedia, reqVO.getMedia())
                .eqIfPresent(ForumPostDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ForumPostDO::getSummary, reqVO.getSummary())
                .eqIfPresent(ForumPostDO::getSort, reqVO.getSort())
                .eqIfPresent(ForumPostDO::getRedEnvelopeId, reqVO.getRedEnvelopeId())
                .eqIfPresent(ForumPostDO::getWeight, reqVO.getWeight())
                .betweenIfPresent(ForumPostDO::getLastReplyTime, reqVO.getLastReplyTime())
                .betweenIfPresent(ForumPostDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ForumPostDO::getId));
    }

    default PageResult<ForumPostDO> selectLastPage(AppForumPostPageReqVO reqVO) {

        String topicId = reqVO.getTopicId() != null ? "," + reqVO.getTopicId() + "," : null;

        // 构建查询条件
        LambdaQueryWrapperX<ForumPostDO> queryWrapper = new LambdaQueryWrapperX<ForumPostDO>()
                .eqIfPresent(ForumPostDO::getStatus, ForumStatusEnum.PUBLISH.getStatus())
                .likeIfPresent(ForumPostDO::getTopicId, topicId);

        // 判断排序逻辑
        if (Boolean.TRUE.equals(reqVO.getIsNew())) {
            // 最新列表
            queryWrapper.orderByDesc(ForumPostDO::getCreateTime);
        } else {
            // 推荐列表
            queryWrapper.orderByDesc(ForumPostDO::getTop, ForumPostDO::getCreateTime);
        }

        return selectPage(reqVO, queryWrapper);

    }

    @Update("UPDATE `bbs_post` SET `like_count` = `like_count` + 1 WHERE `id` = #{id}")
    void incrementPostLike(@Param("id") Long id);

    @Update("UPDATE `bbs_post` SET `like_count` = `like_count` - 1 WHERE `id` = #{id}")
    void decrementPostLike(@Param("id") Long id);

    @Update("UPDATE `bbs_post` SET `collect_count` = `collect_count` + 1 WHERE `id` = #{id}")
    void incrementPostCollect(@Param("id") Long id);

    @Update("UPDATE `bbs_post` SET `collect_count` = `collect_count` - 1 WHERE `id` = #{id}")
    void decrementPostCollect(@Param("id") Long id);

    @Update("UPDATE `bbs_post` SET `view_count` = `view_count` + 1 WHERE `id` = #{id}")
    void updateViewCount(@Param("id") Long id);
}