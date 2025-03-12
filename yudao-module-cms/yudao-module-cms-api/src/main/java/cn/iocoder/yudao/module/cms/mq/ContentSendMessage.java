package cn.iocoder.yudao.module.cms.mq;

import cn.iocoder.yudao.module.cms.mq.dto.MqCatalogDTO;
import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
import cn.iocoder.yudao.module.cms.mq.dto.MqExtendEntityDTO;
import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 21:10
 **/
@Data
public class ContentSendMessage {
    public static final String EXCHANGE = "qthy.cms.site.exchange";
    public static final String QUEUE_ES = "qthy.cms.message.es";
    public static final String QUEUE_CMS = "qthy.cms.message.site";
    public static final String QUEUE_STAT = "qthy.cms.message.stat";
    public static final String QUEUE_MEMBER = "qthy.cms.message.member";

    public static final String TYPE_CREATED = "CONTENT_CREATED";
    public static final String TYPE_UPDATE = "CONTENT_UPDATE";
    public static final String TYPE_BEFORE_UPDATE = "CONTENT_BEFORE_UPDATE";
    public static final String TYPE_AFTER_UPDATE = "CONTENT_AFTER_UPDATE";
    public static final String TYPE_BEFORE_DELETED = "CONTENT_BEFORE_DELETED";
    public static final String TYPE_AFTER_DELETED = "CONTENT_AFTER_DELETED";
    public static final String TYPE_AFTER_PUBLISH = "CONTENT_AFTER_PUBLISH";
    public static final String TYPE_TO_PUBLISH = "CONTENT_TO_PUBLISH";
    public static final String TYPE_AFTER_OFFLINE = "CONTENT_TO_OFFLINE";
    public static final String TYPE_COPY = "CONTENT_COPY";
    public static final String TYPE_EDITOR_INIT = "CONTENT_EDITOR_INIT";

    private MqContentDTO content;

    private MqCatalogDTO Catalog;

    private Boolean add;

    private String messageType;

    private Map<String, Object> params;

    private MqContentDTO copyContent;

    private MqExtendEntityDTO extendEntity;

    private Long tenantId;

}
