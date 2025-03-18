package cn.iocoder.yudao.module.cms.service.comment;

import cn.iocoder.yudao.module.cms.fixed.CommentAuditStatus;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.comment.CommentMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * CMS回复 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsCommentServiceImpl implements CmsCommentService {

    @Resource
    private CommentMapper commentMapper;

    @Override
    public Long createComment(CommentSaveReqVO createReqVO) {
        // 插入
        CommentDO comment = BeanUtils.toBean(createReqVO, CommentDO.class);
        commentMapper.insert(comment);
        // 返回
        return comment.getId();
    }

    @Override
    public void updateComment(CommentSaveReqVO updateReqVO) {
        // 校验存在
        validateCommentExists(updateReqVO.getId());
        // 更新
        CommentDO updateObj = BeanUtils.toBean(updateReqVO, CommentDO.class);
        commentMapper.updateById(updateObj);
    }

    @Override
    public void deleteComment(List<Long> ids) {
        // 删除
        commentMapper.deleteByIds(ids);
    }

    private void validateCommentExists(Long id) {
        if (commentMapper.selectById(id) == null) {
            throw exception(COMMENT_NOT_EXISTS);
        }
    }

    @Override
    public CommentDO getComment(Long id) {
        return commentMapper.selectById(id);
    }

    @Override
    public PageResult<CommentDO> getCommentPage(CommentPageReqVO pageReqVO) {
        return commentMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditComment(AuditCommentReqVO reqVO) {
        int auditStatus = YesOrNo.isYes(reqVO.getAuditFlag()) ? CommentAuditStatus.PASSED : CommentAuditStatus.NOT_PASSED;
        List<CommentDO> list = new ArrayList<>();
        for (Long commentId : reqVO.getCommentIds()){
            CommentDO comment = new CommentDO().setId(commentId).setAuditStatus(auditStatus);
            list.add(comment);
        }
        commentMapper.updateById(list);
    }

}