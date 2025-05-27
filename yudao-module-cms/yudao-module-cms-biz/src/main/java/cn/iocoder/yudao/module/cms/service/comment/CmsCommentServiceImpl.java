package cn.iocoder.yudao.module.cms.service.comment;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.app.comment.vo.CommentVO;
import cn.iocoder.yudao.module.cms.fixed.dict.CommentStatusType;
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
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.comment.CmsCommentMapper;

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


    private final CmsCommentMapper cmsCommentMapper;

    private final MemberStatDataApi memberStatDataService;

    private final MemberExpConfigApi memberExpConfigApi;

    private final AsyncTaskManager asyncTaskManager;

    private final RedissonClient redissonClient;

    private final CmsSensitiveWordService sensitiveWordService;


    @Override
    public Long createComment(CommentSaveReqVO createReqVO) {
        // 插入
        CmsCommentDO comment = BeanUtils.toBean(createReqVO, CmsCommentDO.class);
        comment.setId(IdUtils.getSnowflakeId());
        comment.setUid(-1L);
        comment.setSiteId(ServletUtils.getCurrentSite());
        comment.setIp(ServletUtils.getClientIP());
        comment.setStaff(true);
        // 敏感词过滤
        String content = sensitiveWordService.replaceSensitiveWords(createReqVO.getContent(), null);
        comment.setContent(content);
        cmsCommentMapper.insert(comment);
        // 返回
        return comment.getId();
    }

    //@Override
    //public Long submitComment(CommentSaveReqVO createReqVO) {
    //    // 插入
    //    CmsCommentDO comment = BeanUtils.toBean(createReqVO, CmsCommentDO.class);
    //    comment.setId(IdUtils.getSnowflakeId());
    //    comment.setIp(ServletUtils.getClientIP());
    //    //comment.setLocation(IPUtils.getArea(comment.getIp()).getName());
    //    // 敏感词过滤
    //    String content = sensitiveWordService.replaceSensitiveWords(createReqVO.getContent(), null);
    //    comment.setContent(content);
    //
    //    if (IdUtils.validate(createReqVO.getId())) {
    //        CmsCommentDO parent = this.cmsCommentMapper.selectById(createReqVO.getId());
    //        //if (!comment.getSourceType().equals(parent.getSourceType())
    //        //        || !comment.getSourceId().equals(parent.getSourceId())
    //        //        || parent.getParentId() != 0) {
    //        //    throw new RuntimeException("Reply comment not found: " + createReqVO.getId());
    //        //}
    //        //comment.setReplyUid(createReqVO.getReplyUid());
    //        //comment.setParentId(createReqVO.getId());
    //    }
    //    SpringUtil.publishEvent(new BeforeCommentSubmitEvent(this, comment));
    //    cmsCommentMapper.insert(comment);
    //    SpringUtil.publishEvent(new AfterCommentSubmitEvent(this, comment));
    //
    //    asyncTaskManager.execute(() -> {
    //        // 更新会员评论数量
    //        //memberStatDataService.changeMemberStatData(comment.getUid(), CommentMemberStatData.TYPE, 1);
    //        //// 如果是回复，修改父级评论回复数
    //        //if (comment.getParentId() > 0) {
    //        //    incrCommentReplyCount(comment.getParentId());
    //        //}
    //        // 触发会员经验值操作
    //        //memberExpConfigApi.triggerExpOperation(CommentExpOperation.ID, comment.getUid());
    //    });
    //
    //    // 返回
    //    return comment.getId();
    //}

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


    @Override
    public void deleteComment(List<Long> ids) {
        // 删除
        cmsCommentMapper.deleteByIds(ids);
    }

    private void validateCommentExists(Long id) {
        if (cmsCommentMapper.selectById(id) == null) {
            throw exception(COMMENT_NOT_EXISTS);
        }
    }

    @Override
    public CmsCommentDO getComment(Long id) {
        return cmsCommentMapper.selectById(id);
    }

    @Override
    public PageResult<CmsCommentDO> getCommentPage(CmsCommentPageReqVO pageReqVO) {
        return cmsCommentMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<CmsCommentDO> getCommentReplyPage(CmsCommentPageReqVO reqVO) {
        //return cmsCommentMapper.selectPage(reqVO, new LambdaQueryWrapperX<CmsCommentDO>()
        //        .eqIfPresent(CmsCommentDO::getParentId, reqVO.getCommentId()));
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditComment(AuditCommentReqVO reqVO) {
        int auditStatus = YesOrNo.isYes(reqVO.getAuditFlag()) ? CommentStatusType.PASSED : CommentStatusType.NOT_PASSED;
        List<CmsCommentDO> list = new ArrayList<>();
        for (Long commentId : reqVO.getIds()){
            CmsCommentDO comment = new CmsCommentDO().setId(commentId).setStatus(auditStatus);
            list.add(comment);
        }
        cmsCommentMapper.updateById(list);
    }

    @Override
    public List<CommentVO> getCommentList(String type, Long dataId, Integer limit, Long offset) {
        PageParam param = new PageParam().setPageNo(1).setPageSize(limit);
        //LambdaQueryWrapper<CmsCommentDO> wrapper = new LambdaQueryWrapperX<CmsCommentDO>()
        //        .eq(CmsCommentDO::getSourceId, dataId)
        //        .eq(CmsCommentDO::getParentId, 0L)
        //        .eq(CmsCommentDO::getAuditStatus, CommentAuditStatus.PASSED)
        //        .lt(IdUtils.validate(offset), CmsCommentDO::getId, offset)
        //        .orderByDesc(CmsCommentDO::getId);
        //PageResult<CmsCommentDO> page = cmsCommentMapper.selectPage(param, wrapper);
        //List<CmsCommentDO> list = page.getList();
        //return list.stream().map(comment -> {
        //    CommentVO vo = CommentVO.newInstance(comment);
        //    vo.setUser(this.memberStatDataService.getMemberCache(comment.getUid()));
        //    if (comment.getReplyCount() > 0) {
        //        List<CommentVO> replyList = this.loadCommentReplyList(comment.getId(), 2, 0L)
        //                .stream().map(reply -> {
        //                    CommentVO voReply = CommentVO.newInstance(reply);
        //                    voReply.setUser(this.memberStatDataService.getMemberCache(reply.getUid()));
        //                    if (reply.getReplyUid() > 0) {
        //                        voReply.setReplyUser(this.memberStatDataService.getMemberCache(reply.getReplyUid()));
        //                    }
        //                    return voReply;
        //                }).toList();
        //        vo.setReplyList(replyList);
        //    }
        //    return vo;
        //}).toList();
        return null;

    }

    @Override
    public List<CommentVO> getCommentReplyList(Long commentId, Integer limit, Long offset) {
        List<CmsCommentDO> list = loadCommentReplyList(commentId, limit, offset);
        //return list.stream().map(reply -> {
        //    CommentVO vo = CommentVO.newInstance(reply);
        //    //vo.setUser(this.memberStatDataService.getMemberCache(reply.getUid()));
        //    //if (reply.getReplyUid() > 0) {
        //    //    vo.setReplyUser(this.memberStatDataService.getMemberCache(reply.getReplyUid()));
        //    //}
        //    //return vo;
        //}).toList();
        return null;
    }

    @Override
    public List<CommentVO> getCommentListByMember(String type, Long memberId, Integer limit, Long offset, boolean includeReply) {
        PageParam param = new PageParam().setPageNo(1).setPageSize(limit);
        LambdaQueryWrapper<CmsCommentDO> wrapper = new LambdaQueryWrapperX<CmsCommentDO>()
                //.eq(CmsCommentDO::getSourceType, type)
                //.eq(CmsCommentDO::getUid, memberId)
                //.eq(!includeReply, CmsCommentDO::getParentId, 0)
                //.eq(CmsCommentDO::getAuditStatus, CommentAuditStatus.PASSED)
                .lt(IdUtils.validate(offset), CmsCommentDO::getId, offset)
                .orderByDesc(CmsCommentDO::getId);
        PageResult<CmsCommentDO> page = cmsCommentMapper.selectPage(param, wrapper);

        List<CmsCommentDO> list = page.getList();
        MemberCacheVO memberCache = this.memberStatDataService.getMemberCache(memberId);
        return list.stream().map(comment -> {
            CommentVO vo = CommentVO.newInstance(comment);
            vo.setUser(memberCache);
            //if (comment.getReplyUid() > 0) {
            //    vo.setReplyUser(this.memberStatDataService.getMemberCache(comment.getReplyUid()));
            //}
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
            CmsCommentDO comment = this.cmsCommentMapper.selectById(commentId);
            if (Objects.isNull(comment)) {
                return;
            }
            if (increase) {
                //Long count = this.commentLikeMapper.selectCount(new LambdaQueryWrapper<CommentLikeDO>()
                //        .eq(CommentLikeDO::getCommentId, comment.getId()).eq(CommentLikeDO::getUid, uid));
                //if (count > 0) {
                //    return;
                //}
                comment.setLikeCount(comment.getLikeCount() + 1);
                cmsCommentMapper.updateById(comment);

                //CommentLikeDO commentLike = new CommentLikeDO();
                //commentLike.setCommentId(comment.getId());
                //commentLike.setUid(uid);
                //this.commentLikeMapper.insert(commentLike);
                // 触发会员经验值操作
                //memberExpConfigApi.triggerExpOperation(CommentExpOperation.ID, comment.getUid());
            } else {
                //this.commentLikeMapper.delete(new LambdaQueryWrapper<CommentLikeDO>()
                //        .eq(CommentLikeDO::getCommentId, comment.getId()).eq(CommentLikeDO::getUid, uid));
                comment.setLikeCount(comment.getLikeCount() - 1);
                cmsCommentMapper.updateById(comment);
            }
        } finally {
            lock.unlock();
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserComment(Long commentId, Long userId) {
        CmsCommentDO comment = this.cmsCommentMapper.selectById(commentId);
        if (Objects.isNull(comment)) {
            throw exception(COMMENT_NOT_EXISTS);
        }
        if (Objects.equals(comment.getUid(), userId)) {
            throw exception(API_ACCESS_DENY);
        }

        // 不直接删除，标记为删除状态
        this.cmsCommentMapper.deleteById(commentId);
        //if (IdUtils.validate(comment.getParentId())) {
        //    // 修改上级评论回复数
        //    this.decrCommentReplyCount(comment.getParentId());
        //}
    }

    private void decrCommentReplyCount(Long commentId) {
        this.changeCommentReplyCount(commentId, false);
    }


    private List<CmsCommentDO> loadCommentReplyList(Long commentId, Integer limit, Long offset) {
        PageParam param = new PageParam().setPageNo(1).setPageSize(limit);
        LambdaQueryWrapper<CmsCommentDO> wrapper = new LambdaQueryWrapperX<CmsCommentDO>()
                //.eq(CmsCommentDO::getParentId, commentId)
                //.eq(CmsCommentDO::getAuditStatus, CommentAuditStatus.PASSED)
                .lt(IdUtils.validate(offset), CmsCommentDO::getId, offset)
                .orderByDesc(CmsCommentDO::getId);
        PageResult<CmsCommentDO> page = cmsCommentMapper.selectPage(param, wrapper);
        return page.getList();
    }

}