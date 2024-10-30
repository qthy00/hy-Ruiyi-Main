package cn.iocoder.yudao.module.spider.mq.consumer.collection;

import cn.iocoder.yudao.module.spider.mq.message.collection.CollectionMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-29 14:19
 **/
@Component
@RabbitListener(queues = CollectionMessage.QUEUE)
@Slf4j
public class CollectionConsumer {

    @RabbitHandler
    public void onMessage(CollectionMessage message) {
        log.info("[onMessage][消息内容({})]", message);
        // TODO 资源采集
    }
}
