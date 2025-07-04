package cn.iocoder.yudao.module.statistic.handler;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import cn.iocoder.yudao.module.stat.core.IStatEventHandler;
import cn.iocoder.yudao.module.stat.core.StatEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_TOOL_USAGE_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/4 11:40
 **/
@RequiredArgsConstructor
@Component(IStatEventHandler.BEAN_PREFIX + ToolUsageStatEventHandler.TYPE)
public class ToolUsageStatEventHandler implements IStatEventHandler {

    public static final String TYPE = "tool-usage";

    private final ContentDynamicDataService contentDynamicDataService;

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void handle(StatEvent event) {
        Long contentId = event.getData().get("id").asLong(0);
        String redisKey = formatKey(contentId);
        // 更新Redis数据
        this.stringRedisTemplate.opsForValue().increment(redisKey);
        stringRedisTemplate.expire(redisKey, Duration.ofDays(90));
        // 更新内容浏览量
        if (IdUtils.validate(contentId)) {
            contentDynamicDataService.increaseToolUsage(contentId);
        }
    }


    private static String formatKey(Long contentId) {
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        return String.format(CMS_TOOL_USAGE_MONITOR, contentId, month);
    }

}

