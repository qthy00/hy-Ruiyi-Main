package cn.iocoder.yudao.module.bbs.api.comment;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:15
 **/
public interface BbsCommentApi {

    void updateCommentLikeCount(Long dataId, Integer voteType, Integer oldVoteType);

    void updateCommentReplyLikeCount(Long dataId, Integer voteType, Integer oldVoteType);
}
