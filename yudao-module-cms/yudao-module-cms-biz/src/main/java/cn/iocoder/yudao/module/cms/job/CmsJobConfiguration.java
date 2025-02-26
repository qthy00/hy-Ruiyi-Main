package cn.iocoder.yudao.module.cms.job;

import cn.iocoder.yudao.module.cms.config.properties.AsyncProperties;
import jakarta.annotation.Resource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author Lilia
 * @Description 异步任务线程池配置
 * @date 2025/2/25 20:36
 **/
@Configuration(proxyBeanMethods = false)
@EnableAsync
@EnableConfigurationProperties(AsyncProperties.class)
public class CmsJobConfiguration {

    public static final String CMS_THREAD_POOL_TASK_EXECUTOR = "CMS_TASK_EXECUTOR";

    @Resource
    private AsyncProperties properties;

    @Bean(CMS_THREAD_POOL_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor cmsThreadPoolTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(properties.getPool().getCoreSize()); // 设置核心线程数   12
        executor.setMaxPoolSize(properties.getPool().getMaxSize()); // 设置最大线程数   50
        executor.setKeepAliveSeconds((int) properties.getPool().getKeepAlive().getSeconds()); // 设置空闲时间
        executor.setQueueCapacity(properties.getPool().getQueueCapacity()); // 设置队列大小   500
        executor.setThreadNamePrefix(properties.getPool().getThreadNamePrefix()); // 配置线程池的前缀
        executor.setAllowCoreThreadTimeOut(properties.getPool().isAllowCoreThreadTimeout());
        // 关闭服务是否等待未完成任务执行完
        executor.setWaitForTasksToCompleteOnShutdown(properties.getShutdown().isAwaitTermination());
        // 关闭服务等待未完成任务最大时长
        executor.setAwaitTerminationSeconds((int) properties.getShutdown().getAwaitTerminationPeriod().toSeconds());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy()); // 设置拒绝策略
        // 进行加载
        executor.initialize();
        return executor;
    }
}
