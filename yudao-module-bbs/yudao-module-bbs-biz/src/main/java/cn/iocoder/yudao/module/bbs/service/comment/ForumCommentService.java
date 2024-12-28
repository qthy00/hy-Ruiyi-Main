package cn.iocoder.yudao.module.bbs.service.comment;

import java.util.*;

import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentLikeReqVO;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.bbs.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 论坛评论 Service 接口
 *
 * @author Lilia
 */
public interface ForumCommentService {

    /**
     * 创建论坛评论
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createForumComment(@Valid ForumCommentSaveReqVO createReqVO, String userIp);

    /**
     * 更新论坛评论
     *
     * @param updateReqVO 更新信息
     */
    void updateForumComment(@Valid ForumCommentSaveReqVO updateReqVO);

    /**
     * 删除论坛评论
     *
     * @param id 编号
     */
    void deleteForumComment(Long id);

    /**
     * 获得论坛评论
     *
     * @param id 编号
     * @return 论坛评论
     */
    ForumCommentDO getForumComment(Long id);

    /**
     * 获得论坛评论分页
     *
     * @param pageReqVO 分页查询
     * @return 论坛评论分页
     */
    PageResult<ForumCommentDO> getForumCommentPage(ForumCommentPageReqVO pageReqVO);

    PageResult<ForumCommentDO> getCommentPageByPostId(AppForumCommentPageReqVO pageReqVO);

    void incrementCommentReplyCount(Long commentId);

    Long updateCommentLike(AppForumCommentLikeReqVO reqVO);
}