package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.mq.SiteSendMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 22:58
 **/
@Slf4j
@Component
public class SiteProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void sendSiteCreated(CmsSiteDO siteDO) {
        SiteSendMessage message = new SiteSendMessage()
                .setSiteId(siteDO.getId())
                .setMessageType(SiteSendMessage.TYPE_CREATED);
        rabbitTemplate.convertAndSend(SiteSendMessage.EXCHANGE, "", message);
    }

    public void sendSiteSaved(CmsSiteDO site, Map<String, Object> params) {
        SiteSendMessage message = new SiteSendMessage()
                .setSiteId(site.getId())
                .setConfigProps(site.getConfigProps())
                .setParams(params)
                .setMessageType(SiteSendMessage.TYPE_UPDATE);
        rabbitTemplate.convertAndSend(SiteSendMessage.EXCHANGE, "", message);
    }

    public void sendSiteDeletedBefore(Long siteId) {
        SiteSendMessage message = new SiteSendMessage()
                .setSiteId(siteId)
                .setMessageType(SiteSendMessage.TYPE_BEFORE_DELETED);
        rabbitTemplate.convertAndSend(SiteSendMessage.EXCHANGE, "", message);
    }

    public void sendSiteDeletedAfter(Long siteId) {
        SiteSendMessage message = new SiteSendMessage()
                .setSiteId(siteId)
                .setMessageType(SiteSendMessage.TYPE_AFTER_DELETED);
        rabbitTemplate.convertAndSend(SiteSendMessage.EXCHANGE, "", message);
    }
}
