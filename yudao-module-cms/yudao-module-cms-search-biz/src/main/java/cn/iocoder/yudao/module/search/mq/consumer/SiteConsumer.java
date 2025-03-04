package cn.iocoder.yudao.module.search.mq.consumer;

import cn.iocoder.yudao.module.cms.mq.SiteSendMessage;
import cn.iocoder.yudao.module.search.service.ContentIndexService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 23:04
 **/
@Component
@RabbitListener(queues = SiteSendMessage.QUEUE_ES)
@Slf4j
public class SiteConsumer {

    @Resource
    private ContentIndexService contentIndexService;

    @RabbitHandler
    public void onMessage(SiteSendMessage message) {
        log.info("[onMessage][消息内容({})]", message);
        switch (message.getMessageType()) {
            case SiteSendMessage.TYPE_CREATED:
                if (contentIndexService.isElasticSearchUnavailable()) {
                    return;
                }
                contentIndexService.createIndex(message.getSiteId());
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }

    }
}
