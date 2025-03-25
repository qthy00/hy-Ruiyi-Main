package cn.iocoder.yudao.module.cms.service.model;

import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModelField;

import java.util.List;

/**
 * @author Lilia
 * @Description 元数据模型类型
 * @date 2025/2/22 23:04
 **/
public interface IMetaModelType {

    String BEAN_PREFIX = "MetaModelType_";

    /**
     * 扩展模型字段名前缀（避免与源数据字段冲突）
     */
    String DATA_FIELD_PREFIX = "ModelData_";

    /**
     * 数据表必须包含的字段
     */
    String MODEL_ID_FIELD_NAME = "model_id";

    /**
     * 类型唯一标识
     */
    String getType();

    /**
     * 可用数据表名称固定前缀
     */
    String getTableNamePrefix();

    /**
     * 是否默认表
     */
    String getDefaultTable();

    /**
     * 模型数据表固定字段
     */
    List<MetaModelField> getFixedFields();
}
