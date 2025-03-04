package cn.iocoder.yudao.module.cms.mq.message;

import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 18:29
 **/
@Data
public class CatalogSendMessage {
    public static final String EXCHANGE = "qthy.cms.site.exchange";
    public static final String QUEUE_ES = "qthy.cms.message.es";
    public static final String QUEUE_CMS = "qthy.cms.message.site";

    public static final String TYPE_UPDATE = "CATALOG_UPDATE";

    private Long siteId;

    private Long catalogId;

    private Map<String, String> configProps;

    private String oldPath;

    private String path;

    private String messageType;

    private Map<String, Object> params;

}
