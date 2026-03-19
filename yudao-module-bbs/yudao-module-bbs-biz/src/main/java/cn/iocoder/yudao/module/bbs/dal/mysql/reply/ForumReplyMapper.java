package cn.iocoder.yudao.module.bbs.dal.mysql.reply;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageReqVO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ForumReplyDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.bbs.controller.admin.reply.vo.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 论坛回复 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ForumReplyMapper extends BaseMapperX<ForumReplyDO> {

    default PageResult<ForumReplyDO> selectPage(ReplyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ForumReplyDO>()
                .eqIfPresent(ForumReplyDO::getPid, reqVO.getPid())
                .eqIfPresent(ForumReplyDO::getUid, reqVO.getUid())
                .eqIfPresent(ForumReplyDO::getToUid, reqVO.getToUid())
                .eqIfPresent(ForumReplyDO::getCommentId, reqVO.getCommentId())
                .eqIfPresent(ForumReplyDO::getStaff, reqVO.getStaff())
                .eqIfPresent(ForumReplyDO::getContent, reqVO.getContent())
                .eqIfPresent(ForumReplyDO::getSort, reqVO.getSort())
                .eqIfPresent(ForumReplyDO::getIp, reqVO.getIp())
                .eqIfPresent(ForumReplyDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ForumReplyDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ForumReplyDO::getId));
    }

    List<ForumReplyDO> selectListByCommentIds(@Param("commentIds") Set<Long> commentIds);

    default PageResult<ForumReplyDO> selectPageByCommentId(AppForumCommentPageReqVO pageReqVO){
        return selectPage(pageReqVO, new LambdaQueryWrapperX<ForumReplyDO>()
                .eqIfPresent(ForumReplyDO::getCommentId, pageReqVO.getCommentId())
                .orderByDesc(ForumReplyDO::getId));
    }

    @Update("UPDATE `bbs_reply` SET `like_count` = `like_count` + 1 WHERE `id` = #{id}")
    void incrementReplyLikeCount(@Param("id") Long id);

    @Update("UPDATE `bbs_reply` SET `like_count` = `like_count` - 1 WHERE `id` = #{id}")
    void decrementReplyLikeCount(@Param("id") Long id);

    @Update("UPDATE `bbs_reply` SET `dislike_count` = `dislike_count` + 1 WHERE `id` = #{id}")
    void incrementReplyDislikeCount(@Param("id") Long id);

    @Update("UPDATE `bbs_reply` SET `dislike_count` = `dislike_count` - 1 WHERE `id` = #{id}")
    void decrementReplyDislikeCount(@Param("id") Long id);
}