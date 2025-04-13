package cn.iocoder.yudao.module.cms.service.comment;

import java.util.*;

import cn.iocoder.yudao.module.cms.controller.app.comment.vo.CommentVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import jakarta.validation.constraints.Min;
import org.springframework.transaction.annotation.Transactional;

/**
 * CMS回复 Service 接口
 *
 * @author Lilia
 */
public interface CmsCommentService {

    /**
     * 创建CMS回复
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createComment(@Valid CommentSaveReqVO createReqVO);


    /**
     * 删除CMS回复
     *
     * @param ids 编号
     */
    void deleteComment(List<Long> ids);

    /**
     * 获得CMS回复
     *
     * @param id 编号
     * @return CMS回复
     */
    CommentDO getComment(Long id);

    /**
     * 获得CMS回复分页
     *
     * @param pageReqVO 分页查询
     * @return CMS回复分页
     */
    PageResult<CommentDO> getCommentPage(CommentPageReqVO pageReqVO);
    PageResult<CommentDO> getCommentReplyPage(CommentPageReqVO reqVO);
    /**
     * 审核评论
     */
    void auditComment(AuditCommentReqVO reqVO);

    /**
     * 获取评论列表
     *
     * @param type
     * @param dataId
     * @param limit
     * @param offset
     * @return
     */
    List<CommentVO> getCommentList(String type, Long dataId, Integer limit, Long offset);

    List<CommentVO> getCommentReplyList(@Min(1) Long commentId, Integer limit, Long offset);

    List<CommentVO> getCommentListByMember(String type, Long memberId, Integer limit, Long offset, boolean includeReply);

    /**
     * 评论点赞
     *
     * @param commentId
     * @param uid
     */
    void likeComment(Long commentId, long uid);
    void cancelLikeComment(Long commentId, long uid);

    /**
     * 删除指定用户评论
     *
     * @param userId
     * @param commentId
     */
    void deleteUserComment(@Min(1) Long commentId, Long userId);


}