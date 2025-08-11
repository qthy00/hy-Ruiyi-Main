package cn.iocoder.yudao.module.member.dal.redis;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.system.api.riskEvent.UserRiskEventApi;
import cn.iocoder.yudao.module.system.api.riskEvent.UserRiskEventDTO;
import cn.iocoder.yudao.module.system.enums.riskEvent.UserRiskTypeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.dal.redis.RedisKeyConstants.MEMBER_LOGIN_IP;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.AUTH_MEMBER_LOCKED_IP;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 18:13
 **/
@Repository
@RequiredArgsConstructor
public class MemberLoginIpDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final UserRiskEventApi userRiskEventApi;

    @Value("${qthy.security.login.max-ip-count}")
    private int maxIpCount;

    @Value("${qthy.security.login.ip-duration-minutes}")
    private int ipDurationMinutes;

    private static String formatKey(Long memberId) {
        return String.format(MEMBER_LOGIN_IP, memberId);
    }

    public void validateLoginIp(Long memberId, UserRiskEventDTO dto) {
        String redisKey = formatKey(memberId);
        Long increment = Objects.requireNonNull(stringRedisTemplate.opsForValue().increment(redisKey));

        stringRedisTemplate.expire(redisKey, Duration.ofMinutes(ipDurationMinutes));

        if(increment > maxIpCount){
            if(dto == null){
                dto = new UserRiskEventDTO();
                dto.setId(IdUtils.getSnowflakeId());
                dto.setUserId(memberId);
                dto.setUserType(UserTypeEnum.MEMBER.getValue());
                dto.setRiskLevel(1);
                dto.setIp(ServletUtils.getClientIP());
                dto.setUserAgent(ServletUtils.getUserAgent());
            }
            // 记录风险事件(登录失败记录超过阈值)
            dto.setDescription("IP请求频率异常");
            dto.setRiskType(UserRiskTypeEnum.BOT_LOGIN_ATTEMPT);
            userRiskEventApi.recordRiskEvent(dto);
            throw exception(AUTH_MEMBER_LOCKED_IP);
        }
    }


    public void clearLoginIp(Long memberId) {
        String redisKey = formatKey(memberId);
        stringRedisTemplate.delete(redisKey);
    }

}
