package cn.iocoder.yudao.module.cms.mq.consumer;

import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.service.core.ContentCoreService;
import cn.iocoder.yudao.module.cms.service.model.ModelEventService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 18:35
 **/
@Component
@RabbitListener(queues = CatalogSendMessage.QUEUE_CMS)
@Slf4j
public class CmsCatalogConsumer {

    @Resource
    private ModelEventService modelEventService;

    @Resource
    private ContentCoreService coreService;

    @RabbitHandler
    public void onMessage(CatalogSendMessage message){
        log.info("[onMessage][收到消息栏目]");
        switch (message.getMessageType()) {
            case CatalogSendMessage.TYPE_UPDATE:
                coreService.afterCatalogSave(message);
                modelEventService.afterCatalogSave(message);
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }
    }

}
