package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.mq.message.SiteSendMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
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
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(SiteSendMessage.EXCHANGE, "", message);
    }

    public void sendSiteSaved(CmsSiteDO site, Map<String, Object> params) {
        SiteSendMessage message = new SiteSendMessage()
                .setSiteId(site.getId())
                .setConfigProps(site.getConfigProps())
                .setParams(params)
                .setMessageType(SiteSendMessage.TYPE_UPDATE);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(SiteSendMessage.EXCHANGE, "", message);
    }

    public void sendSiteDeletedBefore(CmsSiteDO site) {
        SiteSendMessage message = new SiteSendMessage()
                .setSite(site)
                .setMessageType(SiteSendMessage.TYPE_BEFORE_DELETED);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(SiteSendMessage.EXCHANGE, "", message);
    }

    public void sendSiteDeletedAfter(CmsSiteDO site) {
        SiteSendMessage message = new SiteSendMessage()
                .setSite(site)
                .setSiteId(site.getId())
                .setMessageType(SiteSendMessage.TYPE_AFTER_DELETED);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(SiteSendMessage.EXCHANGE, "", message);
    }
}
