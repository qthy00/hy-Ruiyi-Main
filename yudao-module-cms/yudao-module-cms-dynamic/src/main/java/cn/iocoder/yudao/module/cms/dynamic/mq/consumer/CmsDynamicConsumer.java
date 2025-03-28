package cn.iocoder.yudao.module.cms.dynamic.mq.consumer;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.dynamic.service.CmsDynamicPageService;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.SiteSendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/24 11:06
 **/
@Component
@RabbitListener(queues = ContentSendMessage.QUEUE_CMS)
@Slf4j
@RequiredArgsConstructor
public class CmsDynamicConsumer {

    private final CmsDynamicPageService dynamicPageService;

    @RabbitHandler
    public void onMessage(SiteSendMessage message) {
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： SiteSendMessage({})]", message);
            return;
        }
        TenantContextHolder.setTenantId(message.getTenantId());
        log.info("[onMessage][消息内容({})]", message);
        if (message.getMessageType().equals(SiteSendMessage.TYPE_BEFORE_DELETED)) {
            dynamicPageService.beforeSiteDelete(message.getSite().getId());
        } else {
            log.error("[onMessage][消息内容({})]", message);
        }

    }
    @RabbitHandler
    public void onMessage(ContentSendMessage message) {
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentSendMessage({})]", message);
        }
    }

    @RabbitHandler
    public void onMessage(CatalogSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： CatalogSendMessage({})]", message);
        }
    }

}
