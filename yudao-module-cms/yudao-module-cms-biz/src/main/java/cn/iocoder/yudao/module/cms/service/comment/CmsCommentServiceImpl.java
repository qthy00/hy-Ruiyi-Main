package cn.iocoder.yudao.module.cms.service.comment;

import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.comment.vo.CommentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentReplyDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.comment.CmsCommentReplyMapper;
import cn.iocoder.yudao.module.cms.fixed.dict.CommentStatusType;
import cn.iocoder.yudao.module.cms.listener.event.AfterCommentSubmitEvent;
import cn.iocoder.yudao.module.cms.listener.event.BeforeCommentSubmitEvent;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableCommentAudit;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.words.CmsSensitiveWordService;
import cn.iocoder.yudao.module.member.enums.like.MemberLikeDataTypeEnum;
import cn.iocoder.yudao.module.member.utils.VoteCounter;
import cn.iocoder.yudao.module.member.api.expconfig.MemberExpConfigApi;
import cn.iocoder.yudao.module.member.api.stat.MemberStatDataApi;
import cn.iocoder.yudao.module.member.dto.MemberCacheVO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.formula.functions.T;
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

    private final CmsSiteService siteService;

    private final CmsContentService contentService;

    private final CmsCommentMapper cmsCommentMapper;

    private final CmsCommentReplyMapper cmsCommentReplyMapper;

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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitComment(CommentSubmitReqVO reqVO) {
        CmsSiteDO site = siteService.getSite(reqVO.getSiteId());
        boolean needAudit = EnableCommentAudit.getValue(site.getConfigProps());

        if (MemberLikeDataTypeEnum.CMS_COMMENT.getCode().equals(reqVO.getDataType())) {
            Optional<CmsContentDO> opt = this.contentService.dao().lambdaQuery()
                    .select(List.of(CmsContentDO::getSiteId))
                    .eq(CmsContentDO::getId, reqVO.getDataId())
                    .oneOpt();
            if (opt.isEmpty()) {
                throw exception(CONTENT_NOT_EXISTS);
            }
            // 插入
            CmsCommentDO comment = BeanUtils.toBean(reqVO, CmsCommentDO.class);
            comment.setId(IdUtils.getSnowflakeId());
            comment.setIp(ServletUtils.getClientIP());
            comment.setStaff(false);
            comment.setPostId(reqVO.getDataId());
            comment.setStatus(needAudit ? CommentStatusType.TO_AUDIT : CommentStatusType.AUTO_PASSED);
            // 敏感词过滤
            String content = sensitiveWordService.replaceSensitiveWords(reqVO.getContent(), null);
            comment.setContent(content);
            if (IdUtils.validate(reqVO.getUid())) {
                MemberCacheVO user = memberStatDataService.getMemberCache(reqVO.getUid());
                comment.setNickname(user.getDisplayName());
            }
            comment.setCreator(reqVO.getUid().toString());
            comment.setUpdater(reqVO.getUid().toString());
            cmsCommentMapper.insert(comment);
            SpringUtil.publishEvent(new AfterCommentSubmitEvent(this, comment.getPostId()));
        } else if (MemberLikeDataTypeEnum.CMS_COMMENT_REPLY.getCode().equals(reqVO.getDataType())) {
            CmsCommentReplyDO reply = BeanUtils.toBean(reqVO, CmsCommentReplyDO.class);
            Long commentId;
            // 回复回复
            if (IdUtils.validate(reqVO.getPid())) {
                CmsCommentReplyDO parentReply = cmsCommentReplyMapper.selectById(reqVO.getPid());
                if (parentReply == null) {
                    throw exception(COMMENT_NOT_EXISTS);
                }
                commentId = parentReply.getCommentId();
                reply.setPid(reqVO.getPid());
            } else {
                // 回复评论
                commentId = reqVO.getCommentId();
                reply.setPid(0L);
            }
            CmsCommentDO comment = getComment(commentId);
            reply.setId(IdUtils.getSnowflakeId());
            reply.setIp(ServletUtils.getClientIP());
            reply.setStaff(false);
            reply.setCommentId(comment.getId());
            reply.setToUid(comment.getUid());
            reply.setToNickname(comment.getNickname());
            reply.setStatus(needAudit ? CommentStatusType.TO_AUDIT : CommentStatusType.AUTO_PASSED);
            reply.setContent(sensitiveWordService.replaceSensitiveWords(reqVO.getContent(), null));

            cmsCommentReplyMapper.insert(reply);
            comment.setReplyCount(comment.getReplyCount() + 1);
            cmsCommentMapper.updateById(comment);
            SpringUtil.publishEvent(new AfterCommentSubmitEvent(this, reqVO.getCommentId()));
        } else {
            throw exception(COMMENT_SUBMIT_ERROR);
        }

        asyncTaskManager.execute(() -> {
            //更新会员评论数量
            memberStatDataService.changeMemberStatData(reqVO.getUid(), CommentMemberStatData.TYPE, 1);
            //触发会员经验值操作
            memberExpConfigApi.triggerExpOperation(CommentExpOperation.ID, reqVO.getUid());
        });
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(List<Long> ids) {
        List<CmsCommentReplyDO> list = cmsCommentReplyMapper.selectList(
                new LambdaQueryWrapper<CmsCommentReplyDO>()
                        .in(CmsCommentReplyDO::getCommentId, ids)
        );
        if (!list.isEmpty()) {
            throw exception(COMMENT_REPLY_EXISTS);
        }

        List<CmsCommentDO> commentList = cmsCommentMapper.selectByIds(ids);
        if (commentList.isEmpty()) {
            return;
        }
        commentList.forEach(comment -> comment.setStatus(CommentStatusType.ADMIN_DELETE));
        // 删除
        cmsCommentMapper.updateBatch(commentList);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserComment(Long commentId, Long userId) {
        CmsCommentDO comment = this.cmsCommentMapper.selectById(commentId);
        if (Objects.isNull(comment)) {
            throw exception(COMMENT_NOT_EXISTS);
        }
        if (!Objects.equals(comment.getUid(), userId)) {
            throw exception(API_ACCESS_DENY);
        }
        // 不直接删除，标记为删除状态
        comment.setStatus(CommentStatusType.USER_DELETE);
        cmsCommentMapper.updateById(comment);
    }


    @Override
    public CmsCommentDO getComment(Long id) {
        CmsCommentDO comment = cmsCommentMapper.selectById(id);
        if (comment == null) {
            throw exception(COMMENT_NOT_EXISTS);
        }
        return comment;
    }

    @Override
    public PageResult<CmsCommentDO> getCommentPage(CmsCommentPageReqVO pageReqVO) {
        return cmsCommentMapper.selectPage(pageReqVO);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditComment(AuditCommentReqVO reqVO) {
        int auditStatus = YesOrNo.isYes(reqVO.getAuditFlag()) ? CommentStatusType.PASSED : CommentStatusType.NOT_PASSED;
        List<CmsCommentDO> list = new ArrayList<>();
        for (Long commentId : reqVO.getIds()) {
            CmsCommentDO comment = new CmsCommentDO().setId(commentId).setStatus(auditStatus);
            list.add(comment);
        }
        cmsCommentMapper.updateById(list);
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
    public void updateLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        CmsCommentDO comment = getComment(dataId);
        VoteCounter counter = new VoteCounter(comment.getLikeCount(), comment.getDislikeCount());
        counter.applyVoteChange(oldVoteType, voteType);

        comment.setLikeCount(counter.getLikeCount());
        comment.setDislikeCount(counter.getDislikeCount());
        cmsCommentMapper.updateById(comment);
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