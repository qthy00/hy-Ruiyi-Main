package cn.iocoder.yudao.module.bbs.dal.mysql.comment;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageReqVO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.bbs.controller.admin.comment.vo.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 论坛评论 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ForumCommentMapper extends BaseMapperX<ForumCommentDO> {

    default PageResult<ForumCommentDO> selectPage(ForumCommentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ForumCommentDO>()
                .eqIfPresent(ForumCommentDO::getUid, reqVO.getUid())
                .eqIfPresent(ForumCommentDO::getPostId, reqVO.getPostId())
                .eqIfPresent(ForumCommentDO::getStaff, reqVO.getStaff())
                .eqIfPresent(ForumCommentDO::getContent, reqVO.getContent())
                .eqIfPresent(ForumCommentDO::getSort, reqVO.getSort())
                .eqIfPresent(ForumCommentDO::getIp, reqVO.getIp())
                .eqIfPresent(ForumCommentDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ForumCommentDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ForumCommentDO::getId));
    }

    default PageResult<ForumCommentDO> selectPageByPostId(AppForumCommentPageReqVO reqVO){
        LambdaQueryWrapperX<ForumCommentDO> eq = new LambdaQueryWrapperX<ForumCommentDO>()
                .eqIfPresent(ForumCommentDO::getPostId, reqVO.getPostId());

        // 判断排序逻辑
        if (Boolean.TRUE.equals(reqVO.getIsNew())) {
            // 最新列表
            eq.orderByDesc(ForumCommentDO::getCreateTime);
        }else {
            eq.orderByAsc(ForumCommentDO::getCreateTime);
        }

        return selectPage(reqVO, eq);
    }

    @Update("UPDATE `bbs_comment` SET `reply_count` = `reply_count` + 1 WHERE `id` = #{id}")
    void incrementCommentReplyCount(@Param("id") Long id);

    @Update("UPDATE `bbs_comment` SET `like_count` = `like_count` + 1 WHERE `id` = #{id}")
    void incrementCommentLikeCount(@Param("id") Long id);

    @Update("UPDATE `bbs_comment` SET `like_count` = `like_count` - 1 WHERE `id` = #{id}")
    void decrementCommentLikeCount(@Param("id") Long id);

    @Update("UPDATE `bbs_comment` SET `dislike_count` = `dislike_count` + 1 WHERE `id` = #{id}")
    void incrementCommentDislikeCount(@Param("id") Long id);

    @Update("UPDATE `bbs_comment` SET `dislike_count` = `dislike_count` - 1 WHERE `id` = #{id}")
    void decrementCommentDislikeCount(@Param("id") Long id);
}