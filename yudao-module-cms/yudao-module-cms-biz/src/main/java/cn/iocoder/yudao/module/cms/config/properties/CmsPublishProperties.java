package cn.iocoder.yudao.module.cms.config.properties;

import cn.iocoder.yudao.module.cms.properties.AsyncProperties;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author Lilia
 * @Description CMS发布配置
 * @date 2025/2/17 20:58
 **/
@Getter
@Setter
@ConfigurationProperties(prefix = CmsPublishProperties.PREFIX)
public class CmsPublishProperties {
    public static final String PREFIX = "qthy.cms.publish";

    /**
     * 启动时清理发布消息队列
     */
    private boolean clearOnStart = true;

    /**
     * 发布消息消费者数量
     */
    private int consumerCount = 2;

    /**
     * 发布策略
     */
    private String strategy;

    private final AsyncProperties.Pool pool = new AsyncProperties.Pool();

    private final AsyncProperties.Shutdown shutdown = new AsyncProperties.Shutdown();
}
