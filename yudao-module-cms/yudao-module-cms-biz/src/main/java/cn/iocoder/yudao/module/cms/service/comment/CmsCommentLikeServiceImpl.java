package cn.iocoder.yudao.module.cms.service.comment;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentLikeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.comment.CommentLikeMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * CMS回复点赞 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsCommentLikeServiceImpl implements CmsCommentLikeService {

    @Resource
    private CommentLikeMapper commentLikeMapper;

    @Override
    public Long createCommentLike(CommentLikeSaveReqVO createReqVO) {
        // 插入
        CommentLikeDO commentLike = BeanUtils.toBean(createReqVO, CommentLikeDO.class);
        commentLikeMapper.insert(commentLike);
        // 返回
        return commentLike.getId();
    }

    @Override
    public void updateCommentLike(CommentLikeSaveReqVO updateReqVO) {
        // 校验存在
        validateCommentLikeExists(updateReqVO.getId());
        // 更新
        CommentLikeDO updateObj = BeanUtils.toBean(updateReqVO, CommentLikeDO.class);
        commentLikeMapper.updateById(updateObj);
    }

    @Override
    public void deleteCommentLike(Long id) {
        // 校验存在
        validateCommentLikeExists(id);
        // 删除
        commentLikeMapper.deleteById(id);
    }

    private void validateCommentLikeExists(Long id) {
        if (commentLikeMapper.selectById(id) == null) {
            throw exception(COMMENT_LIKE_NOT_EXISTS);
        }
    }

    @Override
    public CommentLikeDO getCommentLike(Long id) {
        return commentLikeMapper.selectById(id);
    }

    @Override
    public PageResult<CommentLikeDO> getCommentLikePage(CommentLikePageReqVO pageReqVO) {
        return commentLikeMapper.selectPage(pageReqVO);
    }

}