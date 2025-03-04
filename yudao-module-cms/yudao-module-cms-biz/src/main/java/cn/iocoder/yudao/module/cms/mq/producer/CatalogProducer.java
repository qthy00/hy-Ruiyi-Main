package cn.iocoder.yudao.module.cms.mq.producer;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.mq.message.CatalogSendMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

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
}
