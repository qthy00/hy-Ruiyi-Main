package cn.iocoder.yudao.module.cms.mq.consumer;

import cn.iocoder.yudao.module.cms.mq.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.SiteSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqCatalogDTO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.core.ContentCoreService;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageService;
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

    @Resource
    private CmsContentService contentService;

    @Resource
    private CmsPageWidgetService pageWidgetService;

    @Resource
    private CmsDynamicPageService dynamicPageService;

    @RabbitHandler
    public void onMessage(ContentSendMessage message) {
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentSendMessage({})]", message);
            return;
        }
        log.info("[onMessage][收到内容消息]");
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
                modelEventService.removeModelDataByCatalog(message);
                break;
            case CatalogSendMessage.TYPE_MERGE:
                coreService.onCatalogMergeEvent(message);
                break;
            case CatalogSendMessage.TYPE_CLEARED:
                contentService.deleteContentsByCatalog(message.getCatalogId(), message.getAncestors(),false, message.getOperator());
                pageWidgetService.deletePageWidgetsByCatalog(message.getAncestors());
                modelEventService.removeModelDataByCatalog(message);
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }
    }

    @RabbitHandler
    public void onMessage(SiteSendMessage message) {
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： SiteSendMessage({})]", message);
            return;
        }
        log.info("[onMessage][消息内容({})]", message);
        switch (message.getMessageType()) {
            case SiteSendMessage.TYPE_UPDATE:
                modelEventService.afterSiteSave(message);
                break;
            case SiteSendMessage.TYPE_BEFORE_DELETED:
                dynamicPageService.beforeSiteDelete(message.getSiteId());

                break;
            case SiteSendMessage.TYPE_AFTER_DELETED:
                dynamicPageService.beforeSiteDelete(message.getSiteId());
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }

    }
}
