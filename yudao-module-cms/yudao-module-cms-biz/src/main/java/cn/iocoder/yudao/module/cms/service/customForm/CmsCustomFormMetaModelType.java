package cn.iocoder.yudao.module.cms.service.customForm;

import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModelField;
import cn.iocoder.yudao.module.cms.fixed.dict.MetaFieldType;
import cn.iocoder.yudao.module.cms.service.model.IMetaModelType;
import cn.iocoder.yudao.module.cms.service.model.impl.MetaControlType_Input;
import org.springframework.stereotype.Component;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormData;

import java.util.List;

/**
 * @author Lilia
 * @Description 元数据模型类型：自定义表单
 * @date 2025/2/22 23:21
 **/
@Component(IMetaModelType.BEAN_PREFIX + CmsCustomFormMetaModelType.TYPE)
public class CmsCustomFormMetaModelType implements IMetaModelType {

    public final static String TYPE = "CmsCustomForm";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getTableNamePrefix() {
        return "cms_cfd_";
    }

    @Override
    public String getDefaultTable() {
        return CmsCustomFormData.TABLE_NAME;
    }

    @Override
    public List<MetaModelField> getFixedFields() {
        return List.of(FIELD_DATA_ID, FIELD_SITE_ID, FIELD_MODEL_ID, FIELD_CLIENT_IP, FIELD_UUID, FIELD_CREATE_TIME);
    }

    /**
     * 数据表必须包含的字段
     */
    public static final MetaModelField FIELD_MODEL_ID = new MetaModelField("模型ID", "modelId",
            MODEL_ID_FIELD_NAME, false, MetaControlType_Input.TYPE, MetaFieldType.LONG);

    public static final MetaModelField FIELD_DATA_ID = new MetaModelField("数据ID", "dataId",
            "data_id", true, MetaControlType_Input.TYPE, MetaFieldType.LONG);
    public static final MetaModelField FIELD_SITE_ID = new MetaModelField("站点ID", "siteId",
            "site_id", false, MetaControlType_Input.TYPE, MetaFieldType.LONG);
    public static final MetaModelField FIELD_CLIENT_IP = new MetaModelField("IP", "clientIp",
            "client_ip", false, MetaControlType_Input.TYPE, MetaFieldType.SHORT_TEXT);
    // 用户唯一标识（未登录）
    public static final MetaModelField FIELD_UUID = new MetaModelField("UUID", "uuid",
            "uuid", false, MetaControlType_Input.TYPE, MetaFieldType.MEDIUM_TEXT);
    // 会员ID（已登录）
    public static final MetaModelField FIELD_UID = new MetaModelField("UID", "uid",
            "uid", false, MetaControlType_Input.TYPE, MetaFieldType.LONG);
    public static final MetaModelField FIELD_CREATE_TIME = new MetaModelField("创建时间", "createTime",
            "create_time", false, MetaControlType_Input.TYPE, MetaFieldType.DATETIME);
}
