package cn.iocoder.yudao.module.cms.mq.message;

import cn.iocoder.yudao.module.cms.service.content.IContent;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 12:38
 **/
@Data
public class ContentPrivateMessage {

    public static final String EXCHANGE = "qthy.cms.site.exchange";
    public static final String QUEUE_ES = "qthy.cms.message.es";
    public static final String QUEUE_CMS = "qthy.cms.message.site";
    public static final String QUEUE_STAT = "qthy.cms.message.stat";
    public static final String QUEUE_MEMBER = "qthy.cms.message.member";


    public static final String TYPE_AFTER_PUBLISH = "CONTENT_AFTER_PUBLISH";

    private String messageType;

    private IContent<?> content;

    private Long tenantId;

}
