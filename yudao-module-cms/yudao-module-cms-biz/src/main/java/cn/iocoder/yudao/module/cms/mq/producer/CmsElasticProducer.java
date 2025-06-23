package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.mq.message.CmsElasticMessage;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.member.message.user.MemberUserCreateMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * @author Lilia
 * @Description CMS es Producer
 * @date 2025/6/18 19:15 
 **/
@Slf4j
@Component
public class CmsElasticProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送 {@link CmsElasticMessage} 消息
     *
     * @param siteId 用户编号
     */
    public void sendAfterSiteDeleteMessage(Long siteId) {
        CmsElasticMessage message = new CmsElasticMessage()
                .setMessageType(CmsElasticMessage.TYPE_AFTER_SITE_DELETE)
                .setSiteId(siteId);
        rabbitTemplate.convertAndSend(CmsElasticMessage.EXCHANGE, CmsElasticMessage.QUEUE, message);
    }


    public void sendAfterSiteAddMessage(Long siteId) {
        CmsElasticMessage message = new CmsElasticMessage()
                .setMessageType(CmsElasticMessage.TYPE_AFTER_SITE_ADD)
                .setSiteId(siteId);
        rabbitTemplate.convertAndSend(CmsElasticMessage.EXCHANGE, CmsElasticMessage.QUEUE, message);
    }


    public void sendAfterContentDeleteMessage(Long siteId, Long contentId) {
        CmsElasticMessage message = new CmsElasticMessage()
                .setMessageType(CmsElasticMessage.TYPE_AFTER_CONTENT_DELETE)
                .setContentId(contentId)
                .setSiteId(siteId);
        rabbitTemplate.convertAndSend(CmsElasticMessage.EXCHANGE, CmsElasticMessage.QUEUE, message);
    }

    
    public void sendAfterContentOfflineMessage(Long siteId, Long contentId) {
        CmsElasticMessage message = new CmsElasticMessage()
                .setMessageType(CmsElasticMessage.TYPE_AFTER_CONTENT_OFFLINE)
                .setSiteId(siteId)
                .setContentId(contentId);
        rabbitTemplate.convertAndSend(CmsElasticMessage.EXCHANGE, CmsElasticMessage.QUEUE, message);
    }
    
    
    public void sendAfterCatalogMoveMessage(CmsColumnDO fromCatalog, CmsColumnDO toCatalog, List<CmsColumnDO> children) {
        CmsElasticMessage message = new CmsElasticMessage()
                .setMessageType(CmsElasticMessage.TYPE_AFTER_CATALOG_MOVE)
                .setFromCatalog(fromCatalog)
                .setToCatalog(toCatalog)
                .setChildrenCatalogs(children);
        rabbitTemplate.convertAndSend(CmsElasticMessage.EXCHANGE, CmsElasticMessage.QUEUE, message);

    }


    public void sendAfterQuestionDeleteMessage(List<Long> questionIds, Long siteId) {
        CmsElasticMessage message = new CmsElasticMessage()
                .setSiteId(siteId)
                .setMessageType(CmsElasticMessage.TYPE_AFTER_QUESTION_DELETE)
                .setQuestionIds(questionIds);

        rabbitTemplate.convertAndSend(CmsElasticMessage.EXCHANGE, CmsElasticMessage.QUEUE, message);
    }

    public void sendAfterQuestionUpdateMessage(List<Long> ids, Long siteId) {
        CmsElasticMessage message = new CmsElasticMessage()
                .setSiteId(siteId)
                .setMessageType(CmsElasticMessage.TYPE_AFTER_QUESTION_UPDATE)
                .setQuestionIds(ids);

        rabbitTemplate.convertAndSend(CmsElasticMessage.EXCHANGE, CmsElasticMessage.QUEUE, message);
    }
}
