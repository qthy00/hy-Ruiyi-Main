package cn.iocoder.yudao.module.search.mq.consumer;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.mq.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.SiteSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
import cn.iocoder.yudao.module.cms.mq.message.ContentPrivateMessage;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.search.service.ContentIndexService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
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
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentSendMessage({})]", message);
            return;
        }
        TenantContextHolder.setTenantId(message.getTenantId());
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
            default:
                break;
        }
    }


    @RabbitHandler
    public void onMessage(ContentPrivateMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentPrivateMessage({})]", message);
            return;
        }
        switch (message.getMessageType()) {
            case ContentPrivateMessage.TYPE_AFTER_PUBLISH:
                if (contentIndexService.isElasticSearchUnavailable()) {
                    return;
                }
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
        switch (message.getMessageType()) {
            case CatalogSendMessage.TYPE_MOVED:
                if (contentIndexService.isElasticSearchUnavailable()) {
                    return;
                }
                try{
                    contentIndexService.rebuildCatalog(message.getTargetCatalog(), true);
                }catch (InterruptedException e){
                    throw new RuntimeException(e);
                }
                break;
            default:
                log.error("[onMessage][栏目消息内容({})]", message);
                break;
        }
    }

    @RabbitHandler
    public void onMessage(SiteSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： SiteSendMessage({})]", message);
            return;
        }
        log.info("[onMessage][消息内容({})]", message);
        switch (message.getMessageType()) {
            case SiteSendMessage.TYPE_CREATED:
                if (contentIndexService.isElasticSearchUnavailable()) {
                    return;
                }
                contentIndexService.createIndex(message.getSiteId());
                break;
            case SiteSendMessage.TYPE_AFTER_DELETED:
                if (contentIndexService.isElasticSearchUnavailable()) {
                    return;
                }
                contentIndexService.deleteIndex(message.getSiteId());
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }
    }


}
