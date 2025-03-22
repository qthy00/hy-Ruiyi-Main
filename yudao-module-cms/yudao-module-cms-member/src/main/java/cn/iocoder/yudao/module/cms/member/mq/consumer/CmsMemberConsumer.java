package cn.iocoder.yudao.module.cms.member.mq.consumer;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.SiteSendMessage;
import cn.iocoder.yudao.module.cms.member.service.MemberEventService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 17:48
 **/
@Component
@RabbitListener(queues = ContentSendMessage.QUEUE_MEMBER)
@Slf4j
public class CmsMemberConsumer {

    @Resource
    private MemberEventService memberEventService;

    @RabbitHandler
    public void onMessage(ContentSendMessage message) {
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentSendMessage({})]", message);
            return;
        }
        TenantContextHolder.setTenantId(message.getTenantId());
        log.info("[onMessage][收到 ContentSendMessage({})]", message);
        switch (message.getMessageType()) {
            case ContentSendMessage.TYPE_AFTER_UPDATE:
                memberEventService.afterContentSaveEvent(message);
                break;
            case ContentSendMessage.TYPE_AFTER_DELETED:
                memberEventService.afterContentDeleteEvent(message);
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
        }
    }

    @RabbitHandler
    public void onMessage(SiteSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： SiteSendMessage({})]", message);
        }
    }

}
