package cn.iocoder.yudao.module.cms.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/25 20:43
 **/
@Getter
@ConfigurationProperties(prefix = "qthy.async")
public class AsyncProperties {

    private final Pool pool = new Pool();

    private final Shutdown shutdown = new Shutdown();

    @Setter
    @Getter
    public static class Pool {

        private String threadNamePrefix = "cms-task-";

        /**
         * Queue capacity. An unbounded capacity does not increase the pool and
         * therefore ignores the "max-size" property.
         */
        private int queueCapacity = 500;

        /**
         * Core number of threads.
         */
        private int coreSize = 20;

        /**
         * Maximum allowed number of threads. If tasks are filling up the queue, the
         * pool can expand up to that size to accommodate the load. Ignored if the queue
         * is unbounded.
         */
        private int maxSize = 40;

        /**
         * Whether core threads are allowed to time out. This enables dynamic growing
         * and shrinking of the pool.
         */
        private boolean allowCoreThreadTimeout = true;

        /**
         * Time limit for which threads may remain idle before being terminated.
         */
        private Duration keepAlive = Duration.ofSeconds(60);

    }

    @Setter
    @Getter
    public static class Shutdown {

        /**
         * Whether the executor should wait for scheduled tasks to complete on shutdown.
         */
        private boolean awaitTermination = true;

        /**
         * Maximum time the executor should wait for remaining tasks to complete. Default: 120s.
         */
        private Duration awaitTerminationPeriod = Duration.ofSeconds(120);

    }

}
