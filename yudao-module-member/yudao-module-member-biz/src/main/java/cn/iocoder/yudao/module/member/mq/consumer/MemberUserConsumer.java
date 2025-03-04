package cn.iocoder.yudao.module.member.mq.consumer;

import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.member.service.user.MemberEventService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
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
public class MemberUserConsumer {

    @Resource
    private MemberEventService memberEventService;

    @RabbitListener(queues = ContentSendMessage.QUEUE_MEMBER)
    public void onMessage(ContentSendMessage message) {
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
}
