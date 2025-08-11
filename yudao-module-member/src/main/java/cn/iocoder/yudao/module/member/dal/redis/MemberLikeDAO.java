package cn.iocoder.yudao.module.member.dal.redis;

import cn.iocoder.yudao.module.member.mq.producer.like.MemberLikeProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.dal.redis.RedisKeyConstants.*;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.REPEAT_OPERATION;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 18:13
 **/
@Repository
@RequiredArgsConstructor
public class MemberLikeDAO {

    private final StringRedisTemplate redisTemplate;

    private final MemberLikeProducer likeProducer;

    private static final Duration VOTE_CACHE_TTL = Duration.ofDays(7);



    private static String formatLikeKey(String dataType, Long dataId) {
        return String.format(MEMBER_LIKE, dataType, dataId);
    }

    private static String formatUserLikeKey(Long memberId, String dataType, Long dataId) {
        return String.format(MEMBER_USER_LIKE, memberId, dataType, dataId);
    }

    private static String formatLikeRankKey(String dataType) {
        return String.format(MEMBER_LIKE_RANK, dataType);
    }



    public void vote(Long memberId, String dataType, Long dataId, Integer voteType) {

        String voteKey = formatLikeKey(dataType, dataId);
        String userVoteKey = formatUserLikeKey(memberId, dataType, dataId);
        String rankKey = formatLikeRankKey(dataType);

        String oldVoteStr = redisTemplate.opsForValue().get(userVoteKey);

        if (oldVoteStr != null) {
            int oldVote = Integer.parseInt(oldVoteStr);
             // 如果两次操作相同，则取消操作
             if (oldVote == voteType && oldVote != 0) {
                 throw exception(REPEAT_OPERATION);
             }
              // 删除旧记录
            if (voteType == 0) {
                String oldField = oldVote == 1 ? "up" : "down";
                redisTemplate.opsForHash().increment(voteKey, oldField, -1);
                redisTemplate.delete(userVoteKey); // 删除用户记录
                redisTemplate.opsForZSet().incrementScore(rankKey, String.valueOf(dataId), -1);
                likeProducer.sendMemberLikeFinished(memberId, dataType, dataId, 0);
                return;
            }
            // 改变投票方向（赞 → 踩 / 踩 → 赞）
            String reverseField = oldVote == 1 ? "up" : "down";
            redisTemplate.opsForHash().increment(voteKey, reverseField, -1);

            String newField = voteType == 1 ? "up" : "down";
            redisTemplate.opsForHash().increment(voteKey, newField, 1);

            redisTemplate.opsForValue().set(userVoteKey, String.valueOf(voteType), Duration.ofMinutes(2));
            redisTemplate.opsForZSet().incrementScore(rankKey, String.valueOf(dataId), 1);
            likeProducer.sendMemberLikeFinished(memberId, dataType, dataId, voteType);
            return;
        }

        if (voteType != 0) {
            String voteField = voteType == 1 ? "up" : "down";
            redisTemplate.opsForHash().increment(voteKey, voteField, 1);
            redisTemplate.expire(voteKey, VOTE_CACHE_TTL);
            redisTemplate.opsForValue().set(userVoteKey, String.valueOf(voteType), Duration.ofMinutes(2));
            redisTemplate.opsForZSet().incrementScore(rankKey, String.valueOf(dataId), 1);
            likeProducer.sendMemberLikeFinished(memberId, dataType, dataId, voteType);
        }
    }

    public Map<String, Integer> getVoteStats(String dataType, Long dataId) {
        String voteKey = formatLikeKey(dataType, dataId);
        Map<Object, Object> map = redisTemplate.opsForHash().entries(voteKey);

        int up = Integer.parseInt(map.getOrDefault("up", "0").toString());
        int down = Integer.parseInt(map.getOrDefault("down", "0").toString());

        return Map.of("up", up, "down", down);
    }

}
