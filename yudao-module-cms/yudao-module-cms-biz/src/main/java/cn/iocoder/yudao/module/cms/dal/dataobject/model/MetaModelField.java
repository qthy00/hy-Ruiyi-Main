package cn.iocoder.yudao.module.cms.dal.dataobject.model;

import cn.iocoder.yudao.module.cms.controller.admin.model.vo.FieldOptions;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/22 23:05
 **/
@Data
@NoArgsConstructor
public class MetaModelField {
    private String name;

    private String code;

    private String fieldName;

    private Object fieldValue;

    private boolean editable;

    private String defaultValue;

    private boolean primaryKey;

    private String controlType;

    private String fieldType;

    private FieldOptions options;

    private List<Map<String, Object>> validations;

    public MetaModelField(String name, String code, String fieldName,
                          boolean primaryKey, String controlType, String fieldType) {
        this.name = name;
        this.code = code;
        this.fieldName = fieldName;
        this.primaryKey = primaryKey;
        this.controlType = controlType;
        this.fieldType = fieldType;
    }

    public MetaModelField(CmsModelFieldDO field) {
        this.name = field.getName();
        this.code = field.getCode();
        this.fieldName = field.getFieldName();
        this.controlType = field.getControlType();
        this.fieldType = field.getFieldType();
        this.defaultValue = field.getDefaultValue();
        this.options = field.getOptions();
        this.validations = field.getValidations();
        this.editable = true;
    }
}
