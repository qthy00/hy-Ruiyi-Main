package cn.iocoder.yudao.module.spider.framework.job;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-31 15:25
 **/
@Configuration(proxyBeanMethods = false)
@EnableAsync
public class SpiderJobConfiguration {

    public static final String SPIDER_THREAD_POOL_TASK_EXECUTOR = "SPIDER_THREAD_POOL_TASK_EXECUTOR";

    @Bean(SPIDER_THREAD_POOL_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor spiderThreadPoolTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20); // 设置核心线程数   12
        executor.setMaxPoolSize(40); // 设置最大线程数   50
        executor.setKeepAliveSeconds(60); // 设置空闲时间
        executor.setQueueCapacity(500); // 设置队列大小   500
        executor.setThreadNamePrefix("spider-task-"); // 配置线程池的前缀
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy()); // 设置拒绝策略
        // 进行加载
        executor.initialize();
        return executor;
    }
}
