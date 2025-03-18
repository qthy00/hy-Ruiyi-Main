package cn.iocoder.yudao.module.cms.service.comment;

import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentLikeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * CMS回复点赞 Service 接口
 *
 * @author Lilia
 */
public interface CmsCommentLikeService {

    /**
     * 创建CMS回复点赞
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCommentLike(@Valid CommentLikeSaveReqVO createReqVO);

    /**
     * 更新CMS回复点赞
     *
     * @param updateReqVO 更新信息
     */
    void updateCommentLike(@Valid CommentLikeSaveReqVO updateReqVO);

    /**
     * 删除CMS回复点赞
     *
     * @param id 编号
     */
    void deleteCommentLike(Long id);

    /**
     * 获得CMS回复点赞
     *
     * @param id 编号
     * @return CMS回复点赞
     */
    CommentLikeDO getCommentLike(Long id);

    /**
     * 获得CMS回复点赞分页
     *
     * @param pageReqVO 分页查询
     * @return CMS回复点赞分页
     */
    PageResult<CommentLikeDO> getCommentLikePage(CommentLikePageReqVO pageReqVO);

}