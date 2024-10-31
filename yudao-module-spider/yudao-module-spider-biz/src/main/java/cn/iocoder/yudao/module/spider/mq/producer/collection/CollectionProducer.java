package cn.iocoder.yudao.module.spider.mq.producer.collection;

import cn.iocoder.yudao.module.spider.mq.message.collection.CollectionMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-29 14:19
 **/
@Slf4j
@Component
public class CollectionProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送 {@link CollectionMessage} 消息
     *
     * @param taskId 采集任务编号
     * @param taskName 采集任务名
     */
    public void sendCollectionFinished(Integer taskId, String taskName, Long userId) {
        CollectionMessage message = new CollectionMessage().setTaskId(taskId).setTaskName(taskName).setUserId(userId);
        rabbitTemplate.convertAndSend(CollectionMessage.QUEUE, message);
    }
}
