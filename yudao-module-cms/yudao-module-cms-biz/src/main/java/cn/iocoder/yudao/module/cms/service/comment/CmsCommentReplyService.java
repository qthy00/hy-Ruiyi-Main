package cn.iocoder.yudao.module.cms.service.comment;

import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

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
     * 更新论坛回复
     *
     * @param updateReqVO 更新信息
     */
    void updateCommentReply(@Valid CommentReplySaveReqVO updateReqVO);

    /**
     * 删除论坛回复
     *
     * @param id 编号
     */
    void deleteCommentReply(Long id);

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
    PageResult<CmsCommentReplyDO> getCommentReplyPage(CommentReplyPageReqVO pageReqVO);

}