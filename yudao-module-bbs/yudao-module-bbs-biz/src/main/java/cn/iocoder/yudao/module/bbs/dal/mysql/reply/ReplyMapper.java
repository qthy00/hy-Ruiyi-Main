package cn.iocoder.yudao.module.bbs.dal.mysql.reply;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageReqVO;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ReplyDO;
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
public interface ReplyMapper extends BaseMapperX<ReplyDO> {

    default PageResult<ReplyDO> selectPage(ReplyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ReplyDO>()
                .eqIfPresent(ReplyDO::getPid, reqVO.getPid())
                .eqIfPresent(ReplyDO::getUid, reqVO.getUid())
                .eqIfPresent(ReplyDO::getToUid, reqVO.getToUid())
                .eqIfPresent(ReplyDO::getCommentId, reqVO.getCommentId())
                .eqIfPresent(ReplyDO::getStaff, reqVO.getStaff())
                .eqIfPresent(ReplyDO::getContent, reqVO.getContent())
                .eqIfPresent(ReplyDO::getSort, reqVO.getSort())
                .eqIfPresent(ReplyDO::getIp, reqVO.getIp())
                .eqIfPresent(ReplyDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ReplyDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ReplyDO::getId));
    }

    List<ReplyDO> selectListByCommentIds(@Param("commentIds") Set<Long> commentIds);

    default PageResult<ReplyDO> selectPageByCommentId(AppForumCommentPageReqVO pageReqVO){
        return selectPage(pageReqVO, new LambdaQueryWrapperX<ReplyDO>()
                .eqIfPresent(ReplyDO::getCommentId, pageReqVO.getCommentId())
                .orderByDesc(ReplyDO::getId));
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