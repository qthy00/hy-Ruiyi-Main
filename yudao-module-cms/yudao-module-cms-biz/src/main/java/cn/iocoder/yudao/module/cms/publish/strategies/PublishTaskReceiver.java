package cn.iocoder.yudao.module.cms.publish.strategies;

import cn.iocoder.yudao.module.cms.service.publish.CmsStaticizeService;
import cn.iocoder.yudao.module.cms.publish.IStaticizeType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;

import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 发布任务消费监听
 * @date 2025/2/27 01:25
 **/
@Slf4j
@RequiredArgsConstructor
public class PublishTaskReceiver implements StreamListener<String, MapRecord<String, String, String>> {

    private final static Logger logger = LoggerFactory.getLogger("publish");

    private final CmsStaticizeService cmsStaticizeService;

    private final StringRedisTemplate redisTemplate;

    @Setter
    @Getter
    private Consumer consumer;

    @Override
    public void onMessage(MapRecord<String, String, String> message) {
        String stream = message.getStream();
        if (Objects.nonNull(stream)) {
            try {
                Map<String, String> map = message.getValue();
                String type = MapUtils.getString(map, "type");

                IStaticizeType staticizeType = cmsStaticizeService.getStaticizeType(type);
                if (Objects.nonNull(staticizeType)) {
                    staticizeType.staticize(map.get("id"));
                }
            } catch(Exception e) {
                logger.error("Publish err.", e);
            } finally {
                redisTemplate.opsForStream().acknowledge(
                        stream,
                        RedisStreamPublishStrategy.PublishConsumerGroup,
                        message.getId().getValue()
                );
                redisTemplate.opsForStream().delete(stream, message.getId().getValue());
            }
        }
    }
}
