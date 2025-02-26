package cn.iocoder.yudao.module.cms.mq;

import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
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

    public static final String TYPE_CREATED = "CONTENT_CREATED";
    public static final String TYPE_UPDATE = "CONTENT_UPDATE";
    public static final String TYPE_BEFORE_DELETED = "CONTENT_BEFORE_DELETED";
    public static final String TYPE_AFTER_DELETED = "CONTENT_AFTER_DELETED";

    private MqContentDTO content;

    private String messageType;

}
