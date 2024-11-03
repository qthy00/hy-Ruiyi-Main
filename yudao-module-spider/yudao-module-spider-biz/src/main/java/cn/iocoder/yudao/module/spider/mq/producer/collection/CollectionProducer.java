package cn.iocoder.yudao.module.spider.mq.producer.collection;

import cn.iocoder.yudao.module.spider.enums.CollectionStatus;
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
     * 发送 {@link CollectionMessage} 消息， 采集完毕
     *
     * @param taskId 采集任务编号
     * @param taskName 采集任务名
     */
    public void sendCollectionFinished(Integer taskId, String taskName, Long userId) {
        CollectionMessage message = new CollectionMessage()
                .setTaskId(taskId)
                .setTaskName(taskName)
                .setUserId(userId)
                .setStatus(CollectionStatus.COMPLETED);
        rabbitTemplate.convertAndSend(CollectionMessage.QUEUE, message);
    }

    /**
     * 发送 {@link CollectionMessage} 消息， 采集失败
     *
     * @param taskId 采集任务编号
     * @param taskName 采集任务名
     */
    public void sendCollectionFailed(Integer taskId, String taskName, Long userId) {
        CollectionMessage message = new CollectionMessage()
                .setTaskId(taskId)
                .setTaskName(taskName)
                .setUserId(userId)
                .setStatus(CollectionStatus.FAILED);
        rabbitTemplate.convertAndSend(CollectionMessage.QUEUE, message);
    }

    /**
     * 发送 {@link CollectionMessage} 消息， 开始采集
     *
     * @param taskId 采集任务编号
     */
    public void sendCollectionStarted(Integer taskId, Long userId) {
        CollectionMessage message = new CollectionMessage()
                .setTaskId(taskId)
                .setUserId(userId)
                .setStatus(CollectionStatus.IN_PROGRESS);
        rabbitTemplate.convertAndSend(CollectionMessage.QUEUE, message);
    }

    /**
     * 发送 {@link CollectionMessage} 消息， 恢复暂停的采集
     *
     * @param taskId 采集任务编号
     * @param userId 用户ID
     */
    public void sendCollectionResume(Integer taskId, Long userId) {
        CollectionMessage message = new CollectionMessage()
                .setTaskId(taskId)
                .setUserId(userId)
                .setStatus(CollectionStatus.COLLECT_RESUME);
        rabbitTemplate.convertAndSend(CollectionMessage.QUEUE, message);
    }

    /**
     * 发送 {@link CollectionMessage} 消息， 停止采集
     *
     * @param taskId 采集任务编号
     * @param taskName 采集任务名
     */
    public void sendCollectionStop(Integer taskId, String taskName) {
        CollectionMessage message = new CollectionMessage()
                .setTaskId(taskId)
                .setTaskName(taskName)
                .setStatus(CollectionStatus.COLLECT_STOP);
        rabbitTemplate.convertAndSend(CollectionMessage.QUEUE, message);
    }





}
