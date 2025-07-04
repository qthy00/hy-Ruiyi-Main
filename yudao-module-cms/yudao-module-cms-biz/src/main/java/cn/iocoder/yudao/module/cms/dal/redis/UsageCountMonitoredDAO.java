package cn.iocoder.yudao.module.cms.dal.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_TOOL_USAGE_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/4 12:24
 **/
@Repository
@RequiredArgsConstructor
public class UsageCountMonitoredDAO {

    private final StringRedisTemplate stringRedisTemplate;


    public Long getMonthlyUsage(Long contentId) {
        String redisKey = formatKey(contentId);
        String value = stringRedisTemplate.opsForValue().get(redisKey);
        return value == null ? 0L : Long.parseLong(value);
    }


    private static String formatKey(Long contentId) {
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        return String.format(CMS_TOOL_USAGE_MONITOR, contentId, month);
    }
}
