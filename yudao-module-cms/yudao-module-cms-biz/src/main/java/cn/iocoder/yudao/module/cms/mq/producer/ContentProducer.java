package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 21:13
 **/
@Slf4j
@Component
public class ContentProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void sendContentCreated(IContentType contentType, IContent content) {
        log.info("[sendContentCreated][发送消息 contentId({})]", contentType);
        ContentSendMessage message = new ContentSendMessage();
        MqContentDTO dto = BeanUtils.toBean(content.getContentEntity(), MqContentDTO.class);
        dto.setLink(InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, content.getContentEntity().getId()));
        message.setContent(dto);
        message.setMessageType(ContentSendMessage.TYPE_CREATED);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }
}
