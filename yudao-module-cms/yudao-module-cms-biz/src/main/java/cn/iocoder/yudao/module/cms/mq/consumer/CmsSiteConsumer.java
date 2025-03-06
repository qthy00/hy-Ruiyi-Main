package cn.iocoder.yudao.module.cms.mq.consumer;

import cn.iocoder.yudao.module.cms.mq.SiteSendMessage;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageService;
import cn.iocoder.yudao.module.cms.service.model.ModelEventService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/25 12:29
 **/
@Component
@RabbitListener(queues = SiteSendMessage.QUEUE_CMS)
@Slf4j
public class CmsSiteConsumer {

    @Resource
    private ModelEventService modelEventService;

    @Resource
    private CmsDynamicPageService dynamicPageService;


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
