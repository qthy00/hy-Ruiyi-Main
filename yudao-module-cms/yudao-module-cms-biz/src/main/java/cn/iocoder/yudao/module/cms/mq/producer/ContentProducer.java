package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqCatalogDTO;
import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
import cn.iocoder.yudao.module.cms.mq.dto.MqExtendEntityDTO;
import cn.iocoder.yudao.module.cms.mq.message.ContentPrivateMessage;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.impl.AbstractContent;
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


    public void sendContentCreated(IContentType contentType, IContent<?> content) {
        Long tenantId = TenantContextHolder.getTenantId();
        log.info("[sendContentCreated][发送消息 contentId({})]", contentType);
        ContentSendMessage message = new ContentSendMessage();
        MqContentDTO dto = BeanUtils.toBean(content.getContentEntity(), MqContentDTO.class);
        dto.setLink(InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, content.getContentEntity().getId()));
        message.setContent(dto);
        message.setTenantId(tenantId);
        message.setMessageType(ContentSendMessage.TYPE_CREATED);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentSave(IContent<?> content, boolean add, String type) {
        Long tenantId = TenantContextHolder.getTenantId();
        log.info("[sendContentUpdated][发送消息 CatalogId({})]", content.getCatalogId());
        ContentSendMessage message = new ContentSendMessage();
        MqContentDTO dto = BeanUtils.toBean(content.getContentEntity(), MqContentDTO.class);
        dto.setContentType(content.getContentType());
        MqExtendEntityDTO ExtendDTO = BeanUtils.toBean(content.getExtendEntity(), MqExtendEntityDTO.class);
        MqCatalogDTO catalog = BeanUtils.toBean(content.getCatalog(), MqCatalogDTO.class);
        message.setContent(dto);
        message.setExtendEntity(ExtendDTO);
        message.setCatalog(catalog);
        message.setAdd(add);
        message.setTenantId(tenantId);
        if(type.equals("before")){
            message.setMessageType(ContentSendMessage.TYPE_BEFORE_UPDATE);
        }else{
            message.setMessageType(ContentSendMessage.TYPE_AFTER_UPDATE);
            message.setParams(content.getParams());
        }
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentCopy(CmsContentDO contentEntity, CmsContentDO newContent) {
        Long tenantId = TenantContextHolder.getTenantId();
        ContentSendMessage message = new ContentSendMessage();
        MqContentDTO dto = BeanUtils.toBean(contentEntity, MqContentDTO.class);
        MqContentDTO newDto = BeanUtils.toBean(newContent, MqContentDTO.class);
        message.setContent(dto);
        message.setCopyContent(newDto);
        message.setTenantId(tenantId);
        message.setMessageType(ContentSendMessage.TYPE_COPY);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentMessage(IContent<?> content, String type) {
        Long tenantId = TenantContextHolder.getTenantId();
        ContentSendMessage message = new ContentSendMessage();
        MqContentDTO dto = BeanUtils.toBean(content.getContentEntity(), MqContentDTO.class);
        message.setContent(dto);
        switch (type){
            case ContentSendMessage.TYPE_TO_PUBLISH:
                message.setMessageType(ContentSendMessage.TYPE_TO_PUBLISH);
                break;
            case ContentSendMessage.TYPE_AFTER_OFFLINE:
                message.setMessageType(ContentSendMessage.TYPE_AFTER_OFFLINE);
                break;
            case ContentSendMessage.TYPE_AFTER_DELETED:
                MqCatalogDTO catalog = BeanUtils.toBean(content.getCatalog(), MqCatalogDTO.class);
                message.setCatalog(catalog);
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
        MqContentDTO dto = BeanUtils.toBean(vo, MqContentDTO.class);
        message.setContent(dto);
        message.setMessageType(ContentSendMessage.TYPE_EDITOR_INIT);
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
    }

    public void sendContentPublish(IContent<?> content) {
        Long tenantId = TenantContextHolder.getTenantId();
        ContentPrivateMessage message = new ContentPrivateMessage();
        message.setContent(content);
        message.setTenantId(tenantId);
        message.setMessageType(ContentPrivateMessage.TYPE_AFTER_PUBLISH);

        ContentSendMessage message2 = new ContentSendMessage();
        MqContentDTO dto = BeanUtils.toBean(content.getContentEntity(), MqContentDTO.class);
        message2.setContent(dto);
        message2.setMessageType(ContentSendMessage.TYPE_AFTER_PUBLISH);
        message2.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message);
        rabbitTemplate.convertAndSend(ContentSendMessage.EXCHANGE, "", message2);
    }
}
