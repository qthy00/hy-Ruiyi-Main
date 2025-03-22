package cn.iocoder.yudao.module.cms.mq.message;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.Data;

import java.util.List;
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
    public static final String TYPE_BEFORE_DELETE = "CATALOG_BEFORE_DELETE";
    public static final String TYPE_AFTER_DELETE = "CATALOG_AFTER_DELETE";
    public static final String TYPE_MERGE = "CATALOG_MERGE";
    public static final String TYPE_MOVED = "CATALOG_MOVED";
    public static final String TYPE_CLEARED = "CATALOG_CLEARED";

    private Long siteId;

    private Long catalogId;

    private Map<String, String> configProps;

    private String oldPath;

    private String path;

    private String ancestors;

    private AdminUserRespDTO operator;

    private Map<String, Object> params;

    private CmsColumnDO targetCatalog;

    private List<CmsColumnDO> mergeCatalogs;

    private String messageType;

    private Long tenantId;

}
