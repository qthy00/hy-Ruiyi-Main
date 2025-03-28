package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 18:23
 **/
@Slf4j
@Component
public class CatalogProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void sendCatalogCreated(CmsColumnDO catalog, String oldPath, Map<String, Object> params) {
        log.info("[sendCatalogCreated][发送 Catalog 创建消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setCatalogId(catalog.getId());
        message.setSiteId(catalog.getSiteId());
        message.setOldPath(oldPath);
        message.setPath(catalog.getClassUrl());
        message.setConfigProps(catalog.getConfigProps());
        message.setParams(params);
        message.setMessageType(CatalogSendMessage.TYPE_UPDATE);

        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogBeforeDelete(CmsColumnDO catalog, AdminUserRespDTO operator) {
        log.info("[sendCatalogUpdated][发送 Catalog 删除前消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setCatalogId(catalog.getId());
        message.setAncestors(catalog.getParentList());
        message.setOperator(operator);
        message.setMessageType(CatalogSendMessage.TYPE_BEFORE_DELETE);

        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogAfterDelete(CmsColumnDO catalog) {
        log.info("[sendCatalogUpdated][发送 Catalog 删除后消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setCatalogId(catalog.getId());
        message.setConfigProps(catalog.getConfigProps());
        message.setMessageType(CatalogSendMessage.TYPE_AFTER_DELETE);

        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogMerged(CmsColumnDO catalog, List<CmsColumnDO> list, AdminUserRespDTO operator) {
        log.info("[sendCatalogUpdated][发送 Catalog 合并消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setTargetCatalog(catalog);
        message.setMergeCatalogs(list);
        message.setOperator(operator);
        message.setMessageType(CatalogSendMessage.TYPE_MERGE);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogMoved(CmsColumnDO fromCatalog) {
        log.info("[sendCatalogUpdated][发送 Catalog 移动消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setTargetCatalog(fromCatalog);
        message.setMessageType(CatalogSendMessage.TYPE_MOVED);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogCleared(CmsColumnDO catalog, AdminUserRespDTO operator) {
        log.info("[sendCatalogUpdated][发送 Catalog 清空消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setCatalogId(catalog.getId());
        message.setAncestors(catalog.getParentList());
        message.setConfigProps(catalog.getConfigProps());
        message.setOperator(operator);
        message.setMessageType(CatalogSendMessage.TYPE_CLEARED);
        Long tenantId = TenantContextHolder.getTenantId();
        message.setTenantId(tenantId);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }
}
