package cn.iocoder.yudao.module.search.mq.consumer;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.SiteSendMessage;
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
public class CmsSearchConsumer {

    @Resource
    private ContentIndexService contentIndexService;

    @RabbitHandler
    public void onMessage(ContentSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentSendMessage({})]", message);
            return;
        }
        if (contentIndexService.isElasticSearchUnavailable()) {
            return;
        }
        TenantContextHolder.setTenantId(message.getTenantId());
        switch (message.getMessageType()) {
            case ContentSendMessage.TYPE_AFTER_DELETED:
            case ContentSendMessage.TYPE_AFTER_OFFLINE:
                CmsContentDO content = message.getContent().getContentEntity();
                try {
                    contentIndexService.deleteContentDoc(content.getSiteId(), List.of(content.getId()));
                } catch (IOException e) {
                    log.error("Delete es index document failed: {}", content.getId(), e);
                }
                break;
            case ContentSendMessage.TYPE_AFTER_PUBLISH:
                contentIndexService.createContentDoc(message.getContent());
                break;
            default:
                break;
        }
    }


    @RabbitHandler
    public void onMessage(CatalogSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： CatalogSendMessage({})]", message);
        }
        TenantContextHolder.setTenantId(message.getTenantId());
        if (contentIndexService.isElasticSearchUnavailable()) {
            return;
        }
        if (message.getMessageType().equals(CatalogSendMessage.TYPE_MOVED)) {
            try {
                contentIndexService.rebuildCatalog(message.getTargetCatalog(), true);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @RabbitHandler
    public void onMessage(SiteSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： SiteSendMessage({})]", message);
            return;
        }
        TenantContextHolder.setTenantId(message.getTenantId());
        if (contentIndexService.isElasticSearchUnavailable()) {
            return;
        }
        switch (message.getMessageType()) {
            case SiteSendMessage.TYPE_CREATED:
                contentIndexService.createIndex(message.getSiteId());
                break;
            case SiteSendMessage.TYPE_AFTER_DELETED:
                if(IdUtils.validate(message.getSiteId())){
                    contentIndexService.deleteIndex(message.getSiteId());
                }
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }
    }


}
