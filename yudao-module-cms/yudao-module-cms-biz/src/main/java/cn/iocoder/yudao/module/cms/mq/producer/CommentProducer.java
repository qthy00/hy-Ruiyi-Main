package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentDO;
import cn.iocoder.yudao.module.cms.mq.message.CommentSendMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 15:38
 **/
@Slf4j
@Component
public class CommentProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void sendBeforeCommentSubmit(CommentDO comment) {
        log.info("[sendContentCreated][发送消息 contentId({})]", comment);
        CommentSendMessage message = new CommentSendMessage();

        message.setComment(comment);
        message.setMessageType(CommentSendMessage.TYPE_BEFORE_SUBMIT);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(CommentSendMessage.QUEUE_COMMENT,  message);
    }


    public void sendAfterCommentSubmit(CommentDO comment) {
        log.info("[sendContentCreated][发送消息 contentId({})]", comment);
        CommentSendMessage message = new CommentSendMessage();

        message.setComment(comment);
        message.setMessageType(CommentSendMessage.TYPE_AFTER_SUBMIT);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(CommentSendMessage.QUEUE_COMMENT,  message);
    }
}
