package cn.iocoder.yudao.module.cms.service.comment;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.comment.CmsCommentMapper;
import cn.iocoder.yudao.module.cms.fixed.dict.CommentStatusType;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.comment.CmsCommentReplyMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 论坛回复 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsCommentReplyServiceImpl implements CmsCommentReplyService {


    private final CmsCommentReplyMapper cmsCommentReplyMapper;

    private final CmsCommentMapper cmsCommentMapper;

    private final RedissonClient redissonClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCommentReply(CommentReplySaveReqVO createReqVO) {
        // 插入
        CmsCommentReplyDO commentReply = BeanUtils.toBean(createReqVO, CmsCommentReplyDO.class);
        cmsCommentReplyMapper.insert(commentReply);
        // 增加评论回复数
        incrCommentReplyCount(commentReply.getCommentId());
        // 返回
        return commentReply.getId();

    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCommentReply(List<Long> ids) {
        // 查询所有相关的回复
        List<CmsCommentReplyDO> replyList = cmsCommentReplyMapper.selectByIds(ids);
        if (replyList.isEmpty()) {
            return;
        }
        // 统计每个评论被删除的回复数量
        Map<Long, Long> replyCountMap = replyList.stream()
                .filter(reply -> IdUtils.validate(reply.getCommentId()))
                .peek(reply -> reply.setStatus(CommentStatusType.ADMIN_DELETE))
                .collect(Collectors.groupingBy(CmsCommentReplyDO::getCommentId, Collectors.counting()));

        // 批量更新回复状态
        cmsCommentReplyMapper.updateBatch(replyList);

        // 获取涉及到的评论
        List<Long> commentIds = new ArrayList<>(replyCountMap.keySet());
        List<CmsCommentDO> commentList = cmsCommentMapper.selectByIds(commentIds);
        if (commentList.isEmpty()) {
            return;
        }

        // 减少评论的回复数
        commentList.forEach(comment -> {
            Long reduce = replyCountMap.getOrDefault(comment.getId(), 0L);
            comment.setReplyCount(Math.max(0, comment.getReplyCount() - reduce.intValue()));
        });

        // 批量更新评论
        cmsCommentMapper.updateBatch(commentList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserCommentReply(Long commentId, Long userId) {
        CmsCommentReplyDO comment = this.cmsCommentReplyMapper.selectById(commentId);
        if (Objects.isNull(comment)) {
            throw exception(COMMENT_REPLY_NOT_EXISTS);
        }
        if (!Objects.equals(comment.getUid(), userId)) {
            throw exception(API_ACCESS_DENY);
        }
        // 不直接删除，标记为删除状态
        comment.setStatus(CommentStatusType.USER_DELETE);
        cmsCommentReplyMapper.updateById(comment);
        if (IdUtils.validate(comment.getCommentId())) {
            // 减少评论回复数
            this.decrCommentReplyCount(comment.getCommentId());
        }
    }


    @Override
    public CmsCommentReplyDO getCommentReply(Long id) {
        CmsCommentReplyDO commentReplyDO = cmsCommentReplyMapper.selectById(id);
        if (Objects.isNull(commentReplyDO)) {
            throw exception(COMMENT_REPLY_NOT_EXISTS);
        }
        return commentReplyDO;
    }

    @Override
    public PageResult<CmsCommentReplyDO> getCommentReplyPage(CmsCommentPageReqVO pageReqVO) {
        return cmsCommentReplyMapper.selectPage(pageReqVO);
    }

    @Override
    public void auditComment(AuditCommentReqVO reqVO) {
        int status = YesOrNo.isYes(reqVO.getAuditFlag()) ? CommentStatusType.PASSED : CommentStatusType.NOT_PASSED;
        List<CmsCommentReplyDO> list = new ArrayList<>();
        for (Long id : reqVO.getIds()){
            CmsCommentReplyDO comment = new CmsCommentReplyDO().setId(id).setStatus(status);
            list.add(comment);
        }
        cmsCommentReplyMapper.updateById(list);
    }

    @Override
    public List<CmsCommentReplyDO> getCommentReplyListByCommentIds(List<Long> commentIds) {
        if (commentIds.isEmpty()) {
            return new ArrayList<>();
        }
        return cmsCommentReplyMapper.selectList(
                new LambdaQueryWrapper<CmsCommentReplyDO>()
                        .in(CmsCommentReplyDO::getCommentId, commentIds)
                        .in(CmsCommentReplyDO::getStatus, List.of(CommentStatusType.PASSED, CommentStatusType.AUTO_PASSED))
                        .orderByDesc(CmsCommentReplyDO::getCreateTime)
        );
    }

    @Override
    public void likeComment(Long id, Boolean isLike) {
        changeCommentLikeCount(id, isLike);
    }

    @Override
    public void dislikeComment(Long id, Boolean isDislike) {
        changeCommentDislikeCount(id, isDislike);
    }

    private void changeCommentLikeCount(Long id, boolean isLike) {
        RLock lock = redissonClient.getLock("CommentReplyLike-" + id);
        lock.lock();
        try {
            CmsCommentReplyDO reply = getCommentReply(id);
            if (isLike) {
                reply.setLikeCount(reply.getLikeCount() + 1);
                // 触发会员经验值操作
                //memberExpConfigApi.triggerExpOperation(CommentExpOperation.ID, comment.getUid());
            } else {
                reply.setLikeCount(reply.getLikeCount() - 1);
            }
            cmsCommentReplyMapper.updateById(reply);
        } finally {
            lock.unlock();
        }
    }

    private void changeCommentDislikeCount(Long id, boolean isDislike) {
        RLock lock = redissonClient.getLock("CommentReplyLike-" + id);
        lock.lock();
        try {
            CmsCommentReplyDO reply = getCommentReply(id);
            if (isDislike) {
                reply.setDislikeCount(reply.getDislikeCount() + 1);
                // 触发会员经验值操作
                //memberExpConfigApi.triggerExpOperation(CommentExpOperation.ID, comment.getUid());
            } else {
                reply.setDislikeCount(reply.getDislikeCount() - 1);
            }
            cmsCommentReplyMapper.updateById(reply);
        } finally {
            lock.unlock();
        }
    }




    /**
     * 修改评论回复数+1/-1
     *
     * @param commentId 评论ID
     * @param increase  是否增加
     */
    private void changeCommentReplyCount(Long commentId, boolean increase) {
        RLock lock = redissonClient.getLock("Comment-" + commentId);
        lock.lock();
        try {
            CmsCommentDO comment = this.cmsCommentMapper.selectById(commentId);
            if (Objects.isNull(comment)) {
                return;
            }
            if (increase) {
                comment.setReplyCount(comment.getReplyCount() + 1);
            } else {
                comment.setReplyCount(comment.getReplyCount() - 1);
            }
            cmsCommentMapper.updateById(comment);
        } finally {
            lock.unlock();
        }
    }

    private void incrCommentReplyCount(Long commentId) {
        this.changeCommentReplyCount(commentId, true);
    }

    private void decrCommentReplyCount(Long commentId) {
        this.changeCommentReplyCount(commentId, false);
    }
}