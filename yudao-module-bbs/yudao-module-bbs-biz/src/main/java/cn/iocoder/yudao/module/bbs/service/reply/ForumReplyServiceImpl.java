package cn.iocoder.yudao.module.bbs.service.reply;

import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageReqVO;
import cn.iocoder.yudao.module.bbs.service.comment.ForumCommentService;
import cn.iocoder.yudao.module.member.utils.VoteCounter;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.bbs.controller.admin.reply.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.reply.ForumReplyDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.bbs.dal.mysql.reply.ForumReplyMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bbs.enums.ErrorCodeConstants.*;

/**
 * 论坛回复 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ForumReplyServiceImpl implements ForumReplyService {

    @Resource
    private ForumReplyMapper forumReplyMapper;

    @Resource
    private ForumCommentService forumCommentService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReply(ReplySaveReqVO createReqVO, String userIp) {
        // 插入
        ForumReplyDO reply = BeanUtils.toBean(createReqVO, ForumReplyDO.class);
        reply.setIp(userIp);
        forumReplyMapper.insert(reply);
        forumCommentService.incrementCommentReplyCount(reply.getCommentId());
        // 返回
        return reply.getId();
    }

    @Override
    public void updateReply(ReplySaveReqVO updateReqVO) {
        // 校验存在
        validateReplyExists(updateReqVO.getId());
        // 更新
        ForumReplyDO updateObj = BeanUtils.toBean(updateReqVO, ForumReplyDO.class);
        forumReplyMapper.updateById(updateObj);
    }

    @Override
    public void deleteReply(Long id) {
        // 校验存在
        validateReplyExists(id);
        // 删除
        forumReplyMapper.deleteById(id);
    }

    private void validateReplyExists(Long id) {
        if (forumReplyMapper.selectById(id) == null) {
            throw exception(REPLY_NOT_EXISTS);
        }
    }

    @Override
    public ForumReplyDO getReply(Long id) {
        return forumReplyMapper.selectById(id);
    }

    @Override
    public PageResult<ForumReplyDO> getReplyPage(ReplyPageReqVO pageReqVO) {
        return forumReplyMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ForumReplyDO> getReplyByCommentIds(Set<Long> commentIds) {
        return forumReplyMapper.selectListByCommentIds(commentIds);
    }

    @Override
    public PageResult<ForumReplyDO> getReplyPageByCommentId(AppForumCommentPageReqVO pageReqVO) {
        return forumReplyMapper.selectPageByCommentId(pageReqVO);
    }

    @Override
    public void updateLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        ForumReplyDO reply = getReply(dataId);
        VoteCounter counter = new VoteCounter(reply.getLikeCount(), reply.getDislikeCount());
        counter.applyVoteChange(oldVoteType, voteType);

        reply.setLikeCount(counter.getLikeCount());
        reply.setDislikeCount(counter.getDislikeCount());
        forumReplyMapper.updateById(reply);
    }

}