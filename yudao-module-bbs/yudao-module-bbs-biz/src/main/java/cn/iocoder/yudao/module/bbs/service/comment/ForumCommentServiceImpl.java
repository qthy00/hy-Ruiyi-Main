package cn.iocoder.yudao.module.bbs.service.comment;

import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageReqVO;
import cn.iocoder.yudao.module.member.utils.VoteCounter;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.bbs.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.bbs.dal.mysql.comment.ForumCommentMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bbs.enums.ErrorCodeConstants.*;

/**
 * 论坛评论 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ForumCommentServiceImpl implements ForumCommentService {

    @Resource
    private ForumCommentMapper forumCommentMapper;

    @Override
    public Long createForumComment(ForumCommentSaveReqVO createReqVO, String userIp) {
        // 插入
        ForumCommentDO forumComment = BeanUtils.toBean(createReqVO, ForumCommentDO.class);
        forumComment.setIp(userIp);
        forumCommentMapper.insert(forumComment);
        // 返回
        return forumComment.getId();
    }

    @Override
    public void updateForumComment(ForumCommentSaveReqVO updateReqVO) {
        // 校验存在
        validateForumCommentExists(updateReqVO.getId());
        // 更新
        ForumCommentDO updateObj = BeanUtils.toBean(updateReqVO, ForumCommentDO.class);
        forumCommentMapper.updateById(updateObj);
    }

    @Override
    public void deleteForumComment(Long id) {
        // 校验存在
        validateForumCommentExists(id);
        // 删除
        forumCommentMapper.deleteById(id);
    }

    private void validateForumCommentExists(Long id) {
        if (forumCommentMapper.selectById(id) == null) {
            throw exception(FORUM_COMMENT_NOT_EXISTS);
        }
    }

    @Override
    public ForumCommentDO getForumComment(Long id) {
        ForumCommentDO commentDO = forumCommentMapper.selectById(id);
        if (commentDO == null) {
            throw exception(FORUM_COMMENT_NOT_EXISTS);
        }
        return commentDO;
    }

    @Override
    public PageResult<ForumCommentDO> getForumCommentPage(ForumCommentPageReqVO pageReqVO) {
        return forumCommentMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<ForumCommentDO> getCommentPageByPostId(AppForumCommentPageReqVO reqVO) {
        return forumCommentMapper.selectPageByPostId(reqVO);
    }

    @Override
    public void incrementCommentReplyCount(Long commentId) {
        forumCommentMapper.incrementCommentReplyCount(commentId);
    }


    @Override
    public void updateLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        ForumCommentDO comment = getForumComment(dataId);
        VoteCounter counter = new VoteCounter(comment.getLikeCount(), comment.getDislikeCount());
        counter.applyVoteChange(oldVoteType, voteType);

        comment.setLikeCount(counter.getLikeCount());
        comment.setDislikeCount(counter.getDislikeCount());
        forumCommentMapper.updateById(comment);
    }

}