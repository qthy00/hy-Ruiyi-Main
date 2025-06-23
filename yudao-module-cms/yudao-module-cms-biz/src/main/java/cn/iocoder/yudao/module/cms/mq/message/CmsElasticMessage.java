package cn.iocoder.yudao.module.cms.mq.message;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.N;

import java.io.Serializable;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/18 19:11
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CmsElasticMessage implements Serializable {


    public static final String QUEUE = "qthy.cms.message.es";

    public static final String EXCHANGE = "qthy.cms.site.exchange";


    public static final String TYPE_AFTER_SITE_DELETE = "site_delete";
    public static final String TYPE_AFTER_SITE_ADD = "site_add";
    public static final String TYPE_AFTER_CONTENT_DELETE = "content_delete";
    public static final String TYPE_AFTER_CONTENT_PUBLISH = "content_publish";
    public static final String TYPE_AFTER_CONTENT_OFFLINE = "content_offline";
    public static final String TYPE_AFTER_CATALOG_MOVE = "catalog_move";
    public static final String TYPE_AFTER_QUESTION_DELETE = "question_delete";
    public static final String TYPE_AFTER_QUESTION_UPDATE = "question_update";

    private Long contentId;

    private String messageType;

    private Long siteId;

    private Long tenantId;

    private CmsColumnDO fromCatalog;

    private CmsColumnDO toCatalog;

    private List<CmsColumnDO> childrenCatalogs;

    private List<Long> questionIds;

}
