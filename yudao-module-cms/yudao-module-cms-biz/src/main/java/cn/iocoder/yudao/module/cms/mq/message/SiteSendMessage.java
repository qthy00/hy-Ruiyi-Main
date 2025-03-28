package cn.iocoder.yudao.module.cms.mq.message;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 22:42
 **/
@Data
public class SiteSendMessage {

    public static final String EXCHANGE = "qthy.cms.site.exchange";
    public static final String QUEUE_ES = "qthy.cms.message.es";
    public static final String QUEUE_CMS = "qthy.cms.message.site";

    public static final String TYPE_CREATED = "SITE_CREATED";
    public static final String TYPE_UPDATE = "SITE_UPDATE";
    public static final String TYPE_BEFORE_DELETED = "SITE_BEFORE_DELETED";
    public static final String TYPE_AFTER_DELETED = "SITE_AFTER_DELETED";

    /**
     * 站点ID
     */
    private Long siteId;

    private CmsSiteDO site;
    /**
     * 发布通道配置
     */
    private Map<String, String> configProps;

    private Map<String, Object> params;

    private String messageType;

    private Long tenantId;
}
