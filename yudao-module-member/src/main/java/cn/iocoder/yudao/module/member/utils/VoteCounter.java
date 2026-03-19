package cn.iocoder.yudao.module.member.utils;

import cn.iocoder.yudao.module.member.enums.like.MemberLikeVoteTypeEnum;
import lombok.Getter;

/**
 * @author Lilia
 * @Description 投票计数处理方法
 * @date 2025/5/30 22:14
 **/
@Getter
public class VoteCounter {

    private long likeCount;
    private long dislikeCount;

    public VoteCounter(long like, long dislike) {
        this.likeCount = like;
        this.dislikeCount = dislike;
    }

    public void applyVoteChange(int oldVote, int newVote) {
        int UP = MemberLikeVoteTypeEnum.UP.getCode();
        int DOWN = MemberLikeVoteTypeEnum.DOWN.getCode();
        int CANCEL = MemberLikeVoteTypeEnum.CANCEL.getCode();

        if (oldVote == CANCEL) {
            if (newVote == UP) likeCount++;
            else if (newVote == DOWN) dislikeCount++;
        } else if (oldVote == UP) {
            if (newVote == CANCEL) likeCount--;
            else if (newVote == DOWN) {
                likeCount--;
                dislikeCount++;
            }
        } else if (oldVote == DOWN) {
            if (newVote == CANCEL) dislikeCount--;
            else if (newVote == UP) {
                dislikeCount--;
                likeCount++;
            }
        }
    }

}
