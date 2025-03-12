package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.mq.CatalogSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqCatalogDTO;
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

        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogBeforeDelete(CmsColumnDO catalog, AdminUserRespDTO operator) {
        log.info("[sendCatalogUpdated][发送 Catalog 删除前消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setCatalogId(catalog.getId());
        message.setAncestors(catalog.getParentList());
        message.setOperator(operator);
        message.setMessageType(CatalogSendMessage.TYPE_BEFORE_DELETE);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogAfterDelete(CmsColumnDO catalog) {
        log.info("[sendCatalogUpdated][发送 Catalog 删除后消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setCatalogId(catalog.getId());
        message.setConfigProps(catalog.getConfigProps());
        message.setMessageType(CatalogSendMessage.TYPE_AFTER_DELETE);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogMerged(CmsColumnDO catalog, List<CmsColumnDO> list, AdminUserRespDTO operator) {
        log.info("[sendCatalogUpdated][发送 Catalog 合并消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setTargetCatalog(BeanUtils.toBean(catalog, MqCatalogDTO.class));
        message.setMergeCatalogs(BeanUtils.toBean(list, MqCatalogDTO.class));
        message.setOperator(operator);
        message.setMessageType(CatalogSendMessage.TYPE_MERGE);
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }

    public void sendCatalogMoved(CmsColumnDO fromCatalog) {
        log.info("[sendCatalogUpdated][发送 Catalog 移动消息]");
        CatalogSendMessage message = new CatalogSendMessage();
        message.setTargetCatalog(BeanUtils.toBean(fromCatalog, MqCatalogDTO.class));
        message.setMessageType(CatalogSendMessage.TYPE_MOVED);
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
        rabbitTemplate.convertAndSend(CatalogSendMessage.EXCHANGE, "", message);
    }
}
