package cn.iocoder.yudao.module.cms.service.comment;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.comment.CmsCommentReplyMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 论坛回复 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsCommentReplyServiceImpl implements CmsCommentReplyService {

    @Resource
    private CmsCommentReplyMapper cmsCommentReplyMapper;

    @Override
    public Long createCommentReply(CommentReplySaveReqVO createReqVO) {
        // 插入
        CmsCommentReplyDO commentReply = BeanUtils.toBean(createReqVO, CmsCommentReplyDO.class);
        cmsCommentReplyMapper.insert(commentReply);
        // 返回
        return commentReply.getId();
    }

    @Override
    public void updateCommentReply(CommentReplySaveReqVO updateReqVO) {
        // 校验存在
        validateCommentReplyExists(updateReqVO.getId());
        // 更新
        CmsCommentReplyDO updateObj = BeanUtils.toBean(updateReqVO, CmsCommentReplyDO.class);
        cmsCommentReplyMapper.updateById(updateObj);
    }

    @Override
    public void deleteCommentReply(Long id) {
        // 校验存在
        validateCommentReplyExists(id);
        // 删除
        cmsCommentReplyMapper.deleteById(id);
    }

    private void validateCommentReplyExists(Long id) {
        if (cmsCommentReplyMapper.selectById(id) == null) {
            throw exception(COMMENT_REPLY_NOT_EXISTS);
        }
    }

    @Override
    public CmsCommentReplyDO getCommentReply(Long id) {
        return cmsCommentReplyMapper.selectById(id);
    }

    @Override
    public PageResult<CmsCommentReplyDO> getCommentReplyPage(CommentReplyPageReqVO pageReqVO) {
        return cmsCommentReplyMapper.selectPage(pageReqVO);
    }

}