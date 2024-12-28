package cn.iocoder.yudao.module.bbs.service.comment;

import cn.iocoder.yudao.framework.ip.core.Area;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentLikeReqVO;
import cn.iocoder.yudao.module.bbs.controller.app.comment.vo.AppForumCommentPageReqVO;
import cn.iocoder.yudao.module.member.api.like.MemberLikeApi;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import cn.iocoder.yudao.module.bbs.controller.admin.comment.vo.*;
import cn.iocoder.yudao.module.bbs.dal.dataobject.comment.ForumCommentDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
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

    @Resource
    private MemberLikeApi memberLikeApi;

    // 定义常量
    final String TYPE_UP = "up";
    final int STATUS_ACTIVE = 1;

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
        return forumCommentMapper.selectById(id);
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
    @Transactional(rollbackFor = Exception.class)
    public Long updateCommentLike(AppForumCommentLikeReqVO reqVO) {

        boolean isLikeOperation = this.TYPE_UP.equals(reqVO.getType());
        boolean isActive = reqVO.getStatus() == this.STATUS_ACTIVE;

        if (isLikeOperation) {
            if (isActive) {
                forumCommentMapper.incrementCommentLikeCount(reqVO.getId());
                memberLikeApi.addLike(reqVO.getId(), 1);
            } else {
                forumCommentMapper.decrementCommentLikeCount(reqVO.getId());
                memberLikeApi.removeLike(reqVO.getId(), 1);
            }
        } else {
            if (isActive) {
                forumCommentMapper.incrementCommentDislikeCount(reqVO.getId());
                memberLikeApi.addLike(reqVO.getId(), 2);
            } else {
                forumCommentMapper.decrementCommentDislikeCount(reqVO.getId());
                memberLikeApi.removeLike(reqVO.getId(), 2);
            }
        }
        return isLikeOperation ? forumCommentMapper.selectById(reqVO.getId()).getLikeCount() : 0L;
    }

}