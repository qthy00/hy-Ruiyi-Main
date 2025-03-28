package cn.iocoder.yudao.module.cms.mq.message;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.IContent;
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

    private IContent<?> content;

    private ContentVO contentVO;

    private CmsColumnDO Catalog;

    private Boolean add;

    private Map<String, Object> params;

    private CmsContentDO oldContent;

    private CmsContentDO copyContent;

    private String messageType;

    private Long tenantId;

}
