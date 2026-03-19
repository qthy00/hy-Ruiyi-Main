package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsExtendModelData;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModelField;
import cn.iocoder.yudao.module.cms.fixed.dict.MetaFieldType;
import cn.iocoder.yudao.module.cms.service.model.IMetaModelType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description 元数据模型类型：扩展模型
 * @date 2025/2/22 23:14
 **/
@Component(IMetaModelType.BEAN_PREFIX + CmsExtendMetaModelType.TYPE)
public class CmsExtendMetaModelType implements IMetaModelType {

    public final static String TYPE = "CmsExtend";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getTableNamePrefix() {
        return "cms_exd_";
    }
    @Override
    public String getDefaultTable() {
        return CmsExtendModelData.TABLE_NAME;
    }

    @Override
    public List<MetaModelField> getFixedFields() {
        return List.of(FIELD_MODEL_ID, FIELD_DATA_ID, FIELD_DATA_TYPE);
    }

    /**
     * 数据表必须包含的字段
     */
    public static final MetaModelField FIELD_MODEL_ID = new MetaModelField("模型ID", "modelId",
            MODEL_ID_FIELD_NAME, true, MetaControlType_Input.TYPE, MetaFieldType.LONG);

    public static final MetaModelField FIELD_DATA_ID = new MetaModelField("数据ID", "dataId",
            "data_id", true, MetaControlType_Input.TYPE, MetaFieldType.LONG);

    public static final MetaModelField FIELD_DATA_TYPE = new MetaModelField("数据类型", "dataType",
            "data_type", true, MetaControlType_Input.TYPE, MetaFieldType.SHORT_TEXT);
}
