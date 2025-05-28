package cn.iocoder.yudao.module.cms.service.comment;

import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import jakarta.validation.constraints.Min;

import java.util.List;

/**
 * 论坛回复 Service 接口
 *
 * @author Lilia
 */
public interface CmsCommentReplyService {

    /**
     * 创建论坛回复
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCommentReply(@Valid CommentReplySaveReqVO createReqVO);

    /**
     * 删除论坛回复
     *
     * @param ids 编号
     */
    void deleteCommentReply(List<Long> ids);
    /**
     * 删除指定用户评论
     *
     * @param userId
     * @param commentId
     */
    void deleteUserCommentReply(Long commentId, Long userId);

    /**
     * 获得论坛回复
     *
     * @param id 编号
     * @return 论坛回复
     */
    CmsCommentReplyDO getCommentReply(Long id);

    /**
     * 获得论坛回复分页
     *
     * @param pageReqVO 分页查询
     * @return 论坛回复分页
     */
    PageResult<CmsCommentReplyDO> getCommentReplyPage(CmsCommentPageReqVO pageReqVO);

    void auditComment(AuditCommentReqVO reqVO);

    List<CmsCommentReplyDO> getCommentReplyListByCommentIds(List<Long> commentIds);

    void likeComment(Long id, Boolean isLike);

    void dislikeComment(Long id, Boolean isDislike);
}