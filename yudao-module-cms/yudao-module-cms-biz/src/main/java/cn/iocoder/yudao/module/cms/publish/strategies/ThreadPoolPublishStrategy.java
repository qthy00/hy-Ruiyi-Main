package cn.iocoder.yudao.module.cms.publish.strategies;

import cn.iocoder.yudao.module.cms.config.properties.CmsPublishProperties;
import cn.iocoder.yudao.module.cms.service.publish.CmsStaticizeService;
import cn.iocoder.yudao.module.cms.publish.IPublishStrategy;
import cn.iocoder.yudao.module.cms.publish.IStaticizeType;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author Lilia
 * @Description 发布策略：ThreadPool
 * @date 2025/2/27 01:26
 **/
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = CmsPublishProperties.PREFIX, name = "strategy", havingValue = ThreadPoolPublishStrategy.ID)
public class ThreadPoolPublishStrategy implements IPublishStrategy, CommandLineRunner {

    public static final String ID = "ThreadPool";

    private final CmsPublishProperties properties;

    private final CmsStaticizeService cmsStaticizeService;

    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public void publish(String dataType, String dataId) {
        IStaticizeType staticizeType = cmsStaticizeService.getStaticizeType(dataType);
        if (Objects.nonNull(staticizeType)) {
            threadPoolTaskExecutor.execute(() -> staticizeType.staticize(dataId));
        }
    }

    @Override
    public long getTaskCount() {
        // 返回线程池队列信息
        return threadPoolTaskExecutor.getQueueSize();
    }

    @Override
    public void cleanTasks() {
        // 清空线程池队列
        threadPoolTaskExecutor.getThreadPoolExecutor().getQueue().clear();
    }

    @Override
    public void run(String... args) throws Exception {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix(properties.getPool().getThreadNamePrefix());
        executor.setCorePoolSize(properties.getPool().getCoreSize());
        executor.setQueueCapacity(properties.getPool().getQueueCapacity());
        executor.setMaxPoolSize(properties.getPool().getMaxSize());
        executor.setKeepAliveSeconds((int) properties.getPool().getKeepAlive().getSeconds());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy()); // 默认池满使用调用线程执行
        executor.setAllowCoreThreadTimeOut(this.properties.getPool().isAllowCoreThreadTimeout());
        executor.setWaitForTasksToCompleteOnShutdown(properties.getShutdown().isAwaitTermination());
        executor.setAwaitTerminationSeconds((int) properties.getShutdown().getAwaitTerminationPeriod().toSeconds());
        executor.initialize();
        this.threadPoolTaskExecutor = executor;
    }
}
