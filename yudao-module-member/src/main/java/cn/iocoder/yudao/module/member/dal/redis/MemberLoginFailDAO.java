package cn.iocoder.yudao.module.member.dal.redis;

import cn.iocoder.yudao.module.system.api.riskEvent.UserRiskEventApi;
import cn.iocoder.yudao.module.system.api.riskEvent.UserRiskEventDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.dal.redis.RedisKeyConstants.MEMBER_LOGIN_FAIL;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.AUTH_MEMBER_LOCKED;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 18:13
 **/
@Repository
@RequiredArgsConstructor
public class MemberLoginFailDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final UserRiskEventApi userRiskEventApi;

    @Value("${qthy.security.login.max-fail-count}")
    private int maxFailCount;

    @Value("${qthy.security.login.lock-duration-minutes}")
    private int lockDurationMinutes;

    private static String formatKey(Long memberId) {
        return String.format(MEMBER_LOGIN_FAIL, memberId);
    }

    public void validateLoginFailure(Long memberId, UserRiskEventDTO dto) {
        String redisKey = formatKey(memberId);
        String count = stringRedisTemplate.opsForValue().get(redisKey);
        int failCount = 0;
        if(count != null){
            failCount = Integer.parseInt(count);
        }

        if(failCount >= maxFailCount){
            // 记录风险事件(登录失败记录超过阈值)
            userRiskEventApi.recordRiskEvent(dto);
            throw exception(AUTH_MEMBER_LOCKED);
        }
    }

    public void recordLoginFailure(Long memberId) {
        String redisKey = formatKey(memberId);
        stringRedisTemplate.opsForValue().increment(redisKey);
        stringRedisTemplate.expire(redisKey, Duration.ofMinutes(lockDurationMinutes));

    }

    public void clearLoginFailure(Long memberId) {
        String redisKey = formatKey(memberId);
        stringRedisTemplate.delete(redisKey);
    }

}
