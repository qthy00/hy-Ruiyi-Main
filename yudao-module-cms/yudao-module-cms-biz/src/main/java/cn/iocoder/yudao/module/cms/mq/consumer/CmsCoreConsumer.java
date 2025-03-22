package cn.iocoder.yudao.module.cms.mq.consumer;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.SiteSendMessage;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.content.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.core.ContentCoreService;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageService;
import cn.iocoder.yudao.module.cms.service.link.LinkEventService;
import cn.iocoder.yudao.module.cms.service.media.CmsImageService;
import cn.iocoder.yudao.module.cms.service.media.MediaEventService;
import cn.iocoder.yudao.module.cms.service.model.ModelEventService;
import cn.iocoder.yudao.module.cms.service.words.WordEventService;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class CmsCoreConsumer {

    private final ModelEventService modelEventService;

    private final ContentCoreService coreService;

    private final WordEventService wordEventService;

    private final LinkEventService linkEventService;

    private final MediaEventService mediaEventService;

    private final CmsContentService contentService;

    private final CmsPageWidgetService pageWidgetService;

    private final CmsArticleService articleService;

    private final CmsAdvertisementService advertisementService;

    private final CmsDynamicPageService dynamicPageService;

    @RabbitHandler
    public void onMessage(ContentSendMessage message) {
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentSendMessage({})]", message);
            return;
        }
        TenantContextHolder.setTenantId(message.getTenantId());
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
            case ContentSendMessage.TYPE_EDITOR_INIT:
                modelEventService.afterContentEditorInit(message.getContentVO());
                articleService.afterContentEditorInit(message.getContentVO());
                break;
            case ContentSendMessage.TYPE_AFTER_OFFLINE:
                coreService.afterContentOffline(message);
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
        TenantContextHolder.setTenantId(message.getTenantId());
        log.info("[onMessage][收到栏目消息]");
        switch (message.getMessageType()) {
            case CatalogSendMessage.TYPE_UPDATE:
                coreService.afterCatalogSave(message);
                modelEventService.afterCatalogSave(message);
                break;
            case CatalogSendMessage.TYPE_BEFORE_DELETE:
                // 删除栏目内容
                contentService.deleteContentsByCatalog(message.getCatalogId(), message.getAncestors(), true, message.getOperator());
                // 删除页面部件
                pageWidgetService.deletePageWidgetsByCatalog(message.getAncestors());
                break;
            case CatalogSendMessage.TYPE_AFTER_DELETE:
                modelEventService.removeModelDataByCatalog(message);
                break;
            case CatalogSendMessage.TYPE_MERGE:
                coreService.onCatalogMergeEvent(message);
                break;
            case CatalogSendMessage.TYPE_CLEARED:
                // 删除栏目内容
                contentService.deleteContentsByCatalog(message.getCatalogId(), message.getAncestors(),false, message.getOperator());
                // 删除页面部件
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
        TenantContextHolder.setTenantId(message.getTenantId());
        log.info("[onMessage][消息内容({})]", message);
        switch (message.getMessageType()) {
            case SiteSendMessage.TYPE_UPDATE:
                modelEventService.afterSiteSave(message);
                break;
            case SiteSendMessage.TYPE_BEFORE_DELETED:
                coreService.beforeSiteDelete(message.getSite());
                wordEventService.beforeSiteDelete(message.getSite());
                linkEventService.beforeSiteDelete(message.getSite());
                mediaEventService.beforeSiteDelete(message.getSite());
                articleService.beforeSiteDelete(message.getSite());
                advertisementService.beforeSiteDelete(message.getSite());
                dynamicPageService.beforeSiteDelete(message.getSite().getId());
                break;
            case SiteSendMessage.TYPE_AFTER_DELETED:
                coreService.afterSiteDelete(message.getSite());
                modelEventService.afterSiteDelete(message.getSite());
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }

    }
}
