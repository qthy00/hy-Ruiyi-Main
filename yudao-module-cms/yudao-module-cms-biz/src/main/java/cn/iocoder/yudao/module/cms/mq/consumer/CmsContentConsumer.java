package cn.iocoder.yudao.module.cms.mq.consumer;

import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.service.core.ContentCoreService;
import cn.iocoder.yudao.module.cms.service.model.ModelEventService;
import cn.iocoder.yudao.module.cms.service.words.WordEventService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 06:34
 **/
@Component
@RabbitListener(queues = ContentSendMessage.QUEUE_CMS)
@Slf4j
public class CmsContentConsumer {
    @Resource
    private ModelEventService modelEventService;

    @Resource
    private ContentCoreService coreService;

    @Resource
    private WordEventService wordEventService;

    @RabbitHandler
    public void onMessage(ContentSendMessage message){
        log.info("[onMessage][收到消息栏目]");
        switch (message.getMessageType()) {
            case ContentSendMessage.TYPE_BEFORE_UPDATE:
                wordEventService.beforeContentSave(message);
                break;
            case ContentSendMessage.TYPE_AFTER_UPDATE:
                modelEventService.afterContentSave(message);
                break;
            case ContentSendMessage.TYPE_AFTER_DELETED:
                modelEventService.afterContentDelete(message);
                break;
            case ContentSendMessage.TYPE_COPY:
                modelEventService.afterContentCopy(message);
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }
    }
}
