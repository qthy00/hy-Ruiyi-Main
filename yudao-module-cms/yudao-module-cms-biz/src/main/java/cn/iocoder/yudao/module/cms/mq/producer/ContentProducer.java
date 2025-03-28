package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.mq.message.ContentSendMessage;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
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


    public void sendContentCreated(IContentType contentType, IContent<?> content) {
        log.info("[sendContentCreated][发送消息 contentId({})]", contentType);
        ContentSendMessage message = new ContentSendMessage();
        //MqContentDTO dto = BeanUtils.toBean(content.getContentEntity(), MqContentDTO.class);
        //dto.setLink(InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, content.getContentEntity().getId()));
        //

        message.setContent(content);
        message.setMessageType(ContentSendMessage.TYPE_CREATED);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentSave(IContent<?> content, boolean add, String type) {

        log.info("[sendContentUpdated][发送消息 CatalogId({})]", content.getCatalogId());
        ContentSendMessage message = new ContentSendMessage();
        message.setContent(content);
        message.setCatalog(content.getCatalog());
        message.setAdd(add);

        if(type.equals("before")){
            message.setMessageType(ContentSendMessage.TYPE_BEFORE_UPDATE);
        }else{
            message.setMessageType(ContentSendMessage.TYPE_AFTER_UPDATE);
            message.setParams(content.getParams());
        }
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentCopy(CmsContentDO contentEntity, CmsContentDO newContent) {
        ContentSendMessage message = new ContentSendMessage();
        message.setOldContent(contentEntity);
        message.setCopyContent(newContent);

        message.setMessageType(ContentSendMessage.TYPE_COPY);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentMessage(IContent<?> content, String type) {
        Long tenantId = TenantContextHolder.getTenantId();
        ContentSendMessage message = new ContentSendMessage();
        message.setContent(content);
        switch (type){
            case ContentSendMessage.TYPE_TO_PUBLISH:
                message.setMessageType(ContentSendMessage.TYPE_TO_PUBLISH);
                break;
            case ContentSendMessage.TYPE_AFTER_OFFLINE:
                message.setMessageType(ContentSendMessage.TYPE_AFTER_OFFLINE);
                break;
            case ContentSendMessage.TYPE_AFTER_DELETED:
                message.setCatalog(content.getCatalog());
                message.setMessageType(ContentSendMessage.TYPE_AFTER_DELETED);
            default:
                throw new RuntimeException("未知类型");
        }
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentEditorInit(ContentVO vo) {
        Long tenantId = TenantContextHolder.getTenantId();
        ContentSendMessage message = new ContentSendMessage();
        message.setContentVO(vo);
        message.setMessageType(ContentSendMessage.TYPE_EDITOR_INIT);
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentPublish(IContent<?> content) {
        Long tenantId = TenantContextHolder.getTenantId();
        ContentSendMessage message = new ContentSendMessage();
        message.setContent(content);
        message.setTenantId(tenantId);
        message.setMessageType(ContentSendMessage.TYPE_AFTER_PUBLISH);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentDelete(IContent<?> content) {
        Long tenantId = TenantContextHolder.getTenantId();
        ContentSendMessage message = new ContentSendMessage();
        message.setContent(content);
        message.setTenantId(tenantId);
        message.setMessageType(ContentSendMessage.TYPE_AFTER_DELETED);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }
}
