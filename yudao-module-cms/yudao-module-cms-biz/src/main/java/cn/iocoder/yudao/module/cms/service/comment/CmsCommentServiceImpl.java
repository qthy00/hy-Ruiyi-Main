package cn.iocoder.yudao.module.cms.service.comment;

import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.IP2RegionUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.app.comment.vo.CommentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentLikeDO;
import cn.iocoder.yudao.module.cms.dal.mysql.comment.CommentLikeMapper;
import cn.iocoder.yudao.module.cms.fixed.dict.CommentAuditStatus;
import cn.iocoder.yudao.module.cms.listener.event.AfterCommentSubmitEvent;
import cn.iocoder.yudao.module.cms.listener.event.BeforeCommentSubmitEvent;
import cn.iocoder.yudao.module.cms.service.words.CmsSensitiveWordService;
import cn.iocoder.yudao.module.member.api.expconfig.MemberExpConfigApi;
import cn.iocoder.yudao.module.member.api.stat.MemberStatDataApi;
import cn.iocoder.yudao.module.member.dto.MemberCacheVO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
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
@RequiredArgsConstructor
public class CmsCommentServiceImpl implements CmsCommentService {


    private final CommentMapper commentMapper;

    private final CommentLikeMapper commentLikeMapper;

    private final MemberStatDataApi memberStatDataService;

    private final MemberExpConfigApi memberExpConfigApi;

    private final AsyncTaskManager asyncTaskManager;

    private final RedissonClient redissonClient;

    private final CmsSensitiveWordService sensitiveWordService;


    @Override
    public Long createComment(CommentSaveReqVO createReqVO) {
        // 插入
        CommentDO comment = BeanUtils.toBean(createReqVO, CommentDO.class);
        comment.setId(IdUtils.getSnowflakeId());
        comment.setIp(ServletUtils.getClientIP());
        comment.setUserAgent(ServletUtils.getUserAgent());
        comment.setAuditStatus(CommentAuditStatus.TO_AUDIT);
        comment.setLikeCount(0);
        comment.setParentId(0L);
        comment.setReplyCount(0);
        comment.setReplyUid(0L);
        comment.setLocation(IPUtils.getArea(comment.getIp()).getName());
        comment.setClientType(ServletUtils.getDeviceType(comment.getUserAgent()));
        // 敏感词过滤
        String content = sensitiveWordService.replaceSensitiveWords(createReqVO.getContent(), null);
        comment.setContent(content);

        if (IdUtils.validate(createReqVO.getId())) {
            CommentDO parent = this.commentMapper.selectById(createReqVO.getId());
            if (!comment.getSourceType().equals(parent.getSourceType())
                    || !comment.getSourceId().equals(parent.getSourceId())
                    || parent.getParentId() != 0) {
                throw new RuntimeException("Reply comment not found: " + createReqVO.getId());
            }
            comment.setReplyUid(createReqVO.getReplyUid());
            comment.setParentId(createReqVO.getId());
        }
        SpringUtil.publishEvent(new BeforeCommentSubmitEvent(this, comment));
        commentMapper.insert(comment);
        SpringUtil.publishEvent(new AfterCommentSubmitEvent(this, comment));

        asyncTaskManager.execute(() -> {
            // 更新会员评论数量
            memberStatDataService.changeMemberStatData(comment.getUid(), CommentMemberStatData.TYPE, 1);
            // 如果是回复，修改父级评论回复数
            if (comment.getParentId() > 0) {
                incrCommentReplyCount(comment.getParentId());
            }
            // 触发会员经验值操作
            memberExpConfigApi.triggerExpOperation(CommentExpOperation.ID, comment.getUid());
        });

        // 返回
        return comment.getId();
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
            CommentDO comment = this.commentMapper.selectById(commentId);
            if (Objects.isNull(comment)) {
                return;
            }
            if (increase) {
                comment.setReplyCount(comment.getReplyCount() + 1);
            } else {
                comment.setReplyCount(comment.getReplyCount() - 1);
            }
            commentMapper.updateById(comment);
        } finally {
            lock.unlock();
        }
    }

    private void incrCommentReplyCount(Long commentId) {
        this.changeCommentReplyCount(commentId, true);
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
    public PageResult<CommentDO> getCommentReplyPage(CommentPageReqVO reqVO) {
        return commentMapper.selectPage(reqVO, new LambdaQueryWrapperX<CommentDO>()
                .eqIfPresent(CommentDO::getParentId, reqVO.getCommentId()));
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

    @Override
    public List<CommentVO> getCommentList(String type, Long dataId, Integer limit, Long offset) {
        PageParam param = new PageParam().setPageNo(1).setPageSize(limit);
        LambdaQueryWrapper<CommentDO> wrapper = new LambdaQueryWrapperX<CommentDO>()
                .eq(CommentDO::getSourceId, dataId)
                .eq(CommentDO::getParentId, 0L)
                .eq(CommentDO::getAuditStatus, CommentAuditStatus.PASSED)
                .lt(IdUtils.validate(offset), CommentDO::getId, offset)
                .orderByDesc(CommentDO::getId);
        PageResult<CommentDO> page = commentMapper.selectPage(param, wrapper);
        List<CommentDO> list = page.getList();
        return list.stream().map(comment -> {
            CommentVO vo = CommentVO.newInstance(comment);
            vo.setUser(this.memberStatDataService.getMemberCache(comment.getUid()));
            if (comment.getReplyCount() > 0) {
                List<CommentVO> replyList = this.loadCommentReplyList(comment.getId(), 2, 0L)
                        .stream().map(reply -> {
                            CommentVO voReply = CommentVO.newInstance(reply);
                            voReply.setUser(this.memberStatDataService.getMemberCache(reply.getUid()));
                            if (reply.getReplyUid() > 0) {
                                voReply.setReplyUser(this.memberStatDataService.getMemberCache(reply.getReplyUid()));
                            }
                            return voReply;
                        }).toList();
                vo.setReplyList(replyList);
            }
            return vo;
        }).toList();

    }

    @Override
    public List<CommentVO> getCommentReplyList(Long commentId, Integer limit, Long offset) {
        List<CommentDO> list = loadCommentReplyList(commentId, limit, offset);
        return list.stream().map(reply -> {
            CommentVO vo = CommentVO.newInstance(reply);
            vo.setUser(this.memberStatDataService.getMemberCache(reply.getUid()));
            if (reply.getReplyUid() > 0) {
                vo.setReplyUser(this.memberStatDataService.getMemberCache(reply.getReplyUid()));
            }
            return vo;
        }).toList();
    }

    @Override
    public List<CommentVO> getCommentListByMember(String type, Long memberId, Integer limit, Long offset, boolean includeReply) {
        PageParam param = new PageParam().setPageNo(1).setPageSize(limit);
        LambdaQueryWrapper<CommentDO> wrapper = new LambdaQueryWrapperX<CommentDO>()
                .eq(CommentDO::getSourceType, type)
                .eq(CommentDO::getUid, memberId)
                .eq(!includeReply, CommentDO::getParentId, 0)
                .eq(CommentDO::getAuditStatus, CommentAuditStatus.PASSED)
                .lt(IdUtils.validate(offset), CommentDO::getId, offset)
                .orderByDesc(CommentDO::getId);
        PageResult<CommentDO> page = commentMapper.selectPage(param, wrapper);

        List<CommentDO> list = page.getList();
        MemberCacheVO memberCache = this.memberStatDataService.getMemberCache(memberId);
        return list.stream().map(comment -> {
            CommentVO vo = CommentVO.newInstance(comment);
            vo.setUser(memberCache);
            if (comment.getReplyUid() > 0) {
                vo.setReplyUser(this.memberStatDataService.getMemberCache(comment.getReplyUid()));
            }
            return vo;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeComment(Long commentId, long uid) {
        validateCommentExists(commentId);
        this.incrCommentLikeCount(commentId, uid);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelLikeComment(Long commentId, long uid) {
        validateCommentExists(commentId);

        this.decrCommentLikeCount(commentId, uid);
    }

    private void incrCommentLikeCount(Long commentId, long uid) {
        this.changeCommentLikeCount(commentId, uid, true);
    }

    private void decrCommentLikeCount(Long commentId, long uid) {
        this.changeCommentLikeCount(commentId, uid, false);
    }


    private void changeCommentLikeCount(Long commentId, long uid, boolean increase) {
        RLock lock = redissonClient.getLock("CommentLike-" + commentId);
        lock.lock();
        try {
            CommentDO comment = this.commentMapper.selectById(commentId);
            if (Objects.isNull(comment)) {
                return;
            }
            if (increase) {
                Long count = this.commentLikeMapper.selectCount(new LambdaQueryWrapper<CommentLikeDO>()
                        .eq(CommentLikeDO::getCommentId, comment.getId()).eq(CommentLikeDO::getUid, uid));
                if (count > 0) {
                    return;
                }
                comment.setLikeCount(comment.getLikeCount() + 1);
                commentMapper.updateById(comment);

                CommentLikeDO commentLike = new CommentLikeDO();
                commentLike.setCommentId(comment.getId());
                commentLike.setUid(uid);
                this.commentLikeMapper.insert(commentLike);
                // 触发会员经验值操作
                memberExpConfigApi.triggerExpOperation(CommentExpOperation.ID, comment.getUid());
            } else {
                this.commentLikeMapper.delete(new LambdaQueryWrapper<CommentLikeDO>()
                        .eq(CommentLikeDO::getCommentId, comment.getId()).eq(CommentLikeDO::getUid, uid));
                comment.setLikeCount(comment.getLikeCount() - 1);
                commentMapper.updateById(comment);
            }
        } finally {
            lock.unlock();
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserComment(Long commentId, Long userId) {
        CommentDO comment = this.commentMapper.selectById(commentId);
        if (Objects.isNull(comment)) {
            throw exception(COMMENT_NOT_EXISTS);
        }
        if (Objects.equals(comment.getUid(), userId)) {
            throw exception(API_ACCESS_DENY);
        }

        // 不直接删除，标记为删除状态
        this.commentMapper.deleteById(commentId);
        if (IdUtils.validate(comment.getParentId())) {
            // 修改上级评论回复数
            this.decrCommentReplyCount(comment.getParentId());
        }
    }

    private void decrCommentReplyCount(Long commentId) {
        this.changeCommentReplyCount(commentId, false);
    }


    private List<CommentDO> loadCommentReplyList(Long commentId, Integer limit, Long offset) {
        PageParam param = new PageParam().setPageNo(1).setPageSize(limit);
        LambdaQueryWrapper<CommentDO> wrapper = new LambdaQueryWrapperX<CommentDO>()
                .eq(CommentDO::getParentId, commentId)
                .eq(CommentDO::getAuditStatus, CommentAuditStatus.PASSED)
                .lt(IdUtils.validate(offset), CommentDO::getId, offset)
                .orderByDesc(CommentDO::getId);
        PageResult<CommentDO> page = commentMapper.selectPage(param, wrapper);
        return page.getList();
    }

}