package cn.iocoder.yudao.module.cms.mq.consumer;

import cn.iocoder.yudao.module.cms.mq.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.SiteSendMessage;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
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

    @Resource
    private CmsContentService contentService;

    @Resource
    private CmsPageWidgetService pageWidgetService;

    @RabbitHandler
    public void onMessage(ContentSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentSendMessage({})]", message);
        }
    }

    @RabbitHandler
    public void onMessage(CatalogSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： CatalogSendMessage({})]", message);
            return;
        }
        log.info("[onMessage][收到栏目消息]");
        switch (message.getMessageType()) {
            case CatalogSendMessage.TYPE_UPDATE:
                coreService.afterCatalogSave(message);
                modelEventService.afterCatalogSave(message);
                break;
            case CatalogSendMessage.TYPE_BEFORE_DELETE:
                contentService.deleteContentsByCatalog(message.getCatalogId(), message.getAncestors(), true, message.getOperator());
                pageWidgetService.deletePageWidgetsByCatalog(message.getAncestors());
                break;
            case CatalogSendMessage.TYPE_AFTER_DELETE:
                modelEventService.afterCatalogDelete(message);
                break;
            case CatalogSendMessage.TYPE_MERGE:
                coreService.onCatalogMergeEvent(message);
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }
    }


    @RabbitHandler
    public void onMessage(SiteSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： SiteSendMessage({})]", message);
        }
    }

}
