package cn.iocoder.yudao.module.statistic.mq;

import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.statistic.service.statistic.CmsStatEventService;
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
        log.info("[onMessage][收到消息栏目]");
        switch (message.getMessageType()) {
            case ContentSendMessage.TYPE_AFTER_UPDATE:
                cmsStatEventService.afterContentSave(message);
                break;
            case ContentSendMessage.TYPE_AFTER_DELETED:
                cmsStatEventService.afterContentDelete(message);
                break;
            case ContentSendMessage.TYPE_TO_PUBLISH:
                cmsStatEventService.afterContentToPublish(message);
                break;
            case ContentSendMessage.TYPE_AFTER_PUBLISH:
                cmsStatEventService.afterContentPublish(message);
                break;
            case ContentSendMessage.TYPE_AFTER_OFFLINE:
                cmsStatEventService.afterContentOffline(message);
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }
    }
}
