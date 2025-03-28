package cn.iocoder.yudao.module.statistic.mq;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.message.SiteSendMessage;
import cn.iocoder.yudao.module.statistic.service.impl.CmsStatEventService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:11
 **/
@Component
@RabbitListener(queues = ContentSendMessage.QUEUE_STAT)
@Slf4j
public class CmsStatConsumer {

    @Resource
    private CmsStatEventService cmsStatEventService;

    @RabbitHandler
    public void onMessage(ContentSendMessage message){
        if(message == null || message.getMessageType() == null){
            log.info("[onMessage][没有收到相关消息： ContentSendMessage({})]", message);
            return;
        }
        TenantContextHolder.setTenantId(message.getTenantId());
        log.info("[onMessage][收到消息栏目]");
        switch (message.getMessageType()) {
            case ContentSendMessage.TYPE_AFTER_UPDATE:
            case ContentSendMessage.TYPE_AFTER_DELETED:
            case ContentSendMessage.TYPE_AFTER_PUBLISH:
            case ContentSendMessage.TYPE_TO_PUBLISH:
            case ContentSendMessage.TYPE_AFTER_OFFLINE:
                cmsStatEventService.afterContentOperate(message);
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
