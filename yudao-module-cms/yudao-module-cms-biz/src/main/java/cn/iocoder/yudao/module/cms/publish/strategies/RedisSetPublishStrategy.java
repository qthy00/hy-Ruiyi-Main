package cn.iocoder.yudao.module.cms.publish.strategies;

import cn.iocoder.yudao.module.cms.config.properties.CmsPublishProperties;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.cms.service.publish.CmsStaticizeService;
import cn.iocoder.yudao.module.cms.publish.IPublishStrategy;
import cn.iocoder.yudao.module.cms.publish.IStaticizeType;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.PeriodicTrigger;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 发布策略：Redis Set
 * @date 2025/2/27 01:19
 **/
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = CmsPublishProperties.PREFIX, name = "strategy", havingValue = RedisSetPublishStrategy.ID)
public class RedisSetPublishStrategy implements IPublishStrategy, CommandLineRunner {

    public static final String ID = "RedisSet";

    static final String CACHE_NAME = "cms:publish:list";

    private final StringRedisTemplate redisTemplate;

    private final CmsPublishProperties properties;

    private final CmsStaticizeService cmsStaticizeService;

    private final ThreadPoolTaskScheduler threadPoolTaskScheduler;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public void publish(String dataType, String dataId) {
        redisTemplate.opsForSet().add(CACHE_NAME, dataType+"-"+dataId);
    }

    @Override
    public long getTaskCount() {
        Long size = redisTemplate.opsForSet().size(CACHE_NAME);
        return Objects.requireNonNullElse(size, 0L);
    }

    @Override
    public void cleanTasks() {
        redisTemplate.opsForSet().remove(CACHE_NAME);
    }

    @Override
    public void run(String... args) throws Exception {
        for (int i = 1; i <= properties.getConsumerCount(); i++) {
            // 创建一个3秒间隔执行的定时任务
            PeriodicTrigger periodicTrigger = new PeriodicTrigger(Duration.ofSeconds(3L));
            periodicTrigger.setFixedRate(false);

            AsyncTask task = new AsyncTask() {

                @Override
                public void run0() {
                    String data = null;
                    do {
                        try {
                            data = redisTemplate.opsForSet().pop(CACHE_NAME);
                            if (Objects.nonNull(data)) {
                                String[] split = data.split("-");
                                String dataType = split[0];
                                String dataId = split[1];

                                IStaticizeType staticizeType = cmsStaticizeService.getStaticizeType(dataType);
                                if (Objects.nonNull(staticizeType)) {
                                    staticizeType.staticize(dataId);
                                }
                            }
                        } catch (Exception e) {
                            IStaticizeType.logger.error("静态化失败", e);
                        }
                    } while(Objects.nonNull(data));
                }
            };
            task.setTaskId("cms-publish-" + i);
            task.setType("CMS-PUBLISH");
            threadPoolTaskScheduler.schedule(task, periodicTrigger);
        }
    }
}
