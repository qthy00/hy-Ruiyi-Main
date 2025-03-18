package cn.iocoder.yudao.module.cms.service.comment;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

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
     * 更新CMS回复
     *
     * @param updateReqVO 更新信息
     */
    void updateComment(@Valid CommentSaveReqVO updateReqVO);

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
    /**
     * 审核评论
     */
    void auditComment(AuditCommentReqVO reqVO);
}