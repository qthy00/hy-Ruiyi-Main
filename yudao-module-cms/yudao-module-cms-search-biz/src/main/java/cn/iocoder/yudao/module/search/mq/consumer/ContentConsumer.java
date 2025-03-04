package cn.iocoder.yudao.module.search.mq.consumer;

import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
import cn.iocoder.yudao.module.search.service.ContentIndexService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 19:16
 **/
@Component
@RabbitListener(queues = ContentSendMessage.QUEUE_ES)
@Slf4j
public class ContentConsumer {

    @Resource
    private ContentIndexService contentIndexService;

    @RabbitHandler
    public void onMessage(ContentSendMessage message){
        switch (message.getMessageType()) {
            case ContentSendMessage.TYPE_AFTER_DELETED:
            case ContentSendMessage.TYPE_AFTER_OFFLINE:
                if (contentIndexService.isElasticSearchUnavailable()) {
                    return;
                }
                MqContentDTO content = message.getContent();
                try {
                    contentIndexService.deleteContentDoc(content.getSiteId(), List.of(content.getId()));
                } catch (IOException e) {
                    log.error("Delete es index document failed: {}", content.getId(), e);
                }
                break;
            case ContentSendMessage.TYPE_BEFORE_UPDATE:
                log.info("[onMessage][收到消息栏目]");
                break;
            case ContentSendMessage.TYPE_AFTER_UPDATE:
        }
    }


}
