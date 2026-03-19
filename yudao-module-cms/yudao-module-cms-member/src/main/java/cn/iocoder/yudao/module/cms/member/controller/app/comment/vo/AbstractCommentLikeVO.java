package cn.iocoder.yudao.module.cms.member.controller.app.comment.vo;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/31 04:06
 **/
public interface AbstractCommentLikeVO {

    void setLikedByCurrentUser(boolean liked);
    void setDislikedByCurrentUser(boolean disliked);
}
