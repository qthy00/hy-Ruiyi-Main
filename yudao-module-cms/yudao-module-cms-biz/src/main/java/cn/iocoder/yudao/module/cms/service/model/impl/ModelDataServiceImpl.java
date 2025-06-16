package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.utils.SqlBuilder;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.CmsModelDataRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModel;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModelField;
import cn.iocoder.yudao.module.cms.fixed.dict.ModelDataType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.model.*;
import cn.iocoder.yudao.module.cms.service.property.impl.ContentExtendModelProperty;
import cn.iocoder.yudao.module.cms.utils.ModelUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/25 13:51
 **/

@Service
@RequiredArgsConstructor
public class ModelDataServiceImpl implements IModelDataService {

    private final Map<String, IMetaControlType> controlTypeMap;

    private final Map<String, IMetaFieldValidation> fieldValidationMap;

    private final CmsModelService modelService;

    private final CmsColumnService catalogService;

    private IMetaControlType getControlType(String type) {
        return controlTypeMap.get(IMetaControlType.BEAN_PREFIX + type);
    }

    private IMetaFieldValidation getFieldValidation(String type) {
        return fieldValidationMap.get(IMetaFieldValidation.BEAN_PREFIX + type);
    }

    @Override
    public List<CmsModelDataRespVO> getModelData(Long modelId, String dataType, Long dataId) {
        MetaModel metaModel = modelService.getMetaModel(modelId);
        if (Objects.isNull(metaModel)) {
            return List.of();
        }
        Map<String, Object> data = getModelDataByPkValue(modelId,
                Map.of(
                        CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
                        CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), dataType,
                        CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
                ));
        List<CmsModelDataRespVO> list = new ArrayList<>();
        metaModel.getFields().forEach(f -> {
            Object fv = data.get(f.getCode());
            if (Objects.isNull(fv)) {
                fv = ObjectUtils.nonNullOrElseAsString(f.getDefaultValue(), Object::toString);
            }
            CmsModelDataRespVO dto = new CmsModelDataRespVO();
            dto.setLabel(f.getName());
            dto.setFieldName(IMetaModelType.DATA_FIELD_PREFIX + f.getCode());
            dto.setControlType(f.getControlType());
            dto.setFieldType(f.getFieldType());
            dto.setValidations(f.getValidations());
            dto.setOptions(ModelUtils.getOptions(f.getOptions()));
            dto.setValue(fv);

            list.add(dto);
        });
        return list;
    }

    @Override
    public List<CmsModelDataRespVO> getModelData(CmsContentDO content, List<CmsColumnDO> catalogs) {
        if (CollUtil.isEmpty(catalogs)) return List.of();

        List<CmsModelDataRespVO> list = new ArrayList<>();
        for (CmsColumnDO catalog : catalogs) {
            String modelId = ContentExtendModelProperty.getValue(catalog.getConfigProps());
            if (!NumberUtils.isCreatable(modelId)) {
                return List.of();
            }
            List<CmsModelDataRespVO> modelData = this.getModelData(Long.valueOf(modelId), ModelDataType.CONTENT, content.getId());
            list.addAll(modelData);
        }

        return list;
    }

    @Override
    public void saveModelData(Long modelId, Map<String, Object> params) {
        CmsModelDO model = modelService.getMetaModel(modelId).getModel();

        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getOwnerType());
        List<MetaModelField> primaryKeys = mmt.getFixedFields().stream()
                .filter(MetaModelField::isPrimaryKey).toList();
        if (primaryKeys.isEmpty()) {
            throw new RuntimeException("Meta model primary key not defined.");
        }
        SqlBuilder sqlBuilder = new SqlBuilder().selectAll().from(model.getTableName()).where();
        for (int i = 0; i < primaryKeys.size(); i++) {
            if (i > 0) {
                sqlBuilder.and();
            }
            MetaModelField pkField = primaryKeys.get(i);
            Object fieldValue = params.get(pkField.getCode());
            if (Objects.isNull(fieldValue)) {
                throw new RuntimeException("Meta model primary key `" + pkField.getCode() + "` value cannot be null.");
            }
            sqlBuilder.eq(pkField.getFieldName(), fieldValue);
        }
        long count = sqlBuilder.selectCount();
        if (count > 0) {
            this.updateModelData(modelId, params);
        } else {
            this.addModelData(modelId, params);
        }
    }

    @Override
    public void addModelData(Long modelId, Map<String, Object> data) {
        MetaModel model = this.modelService.getMetaModel(modelId);

        final Map<String, String> fieldValues = parseFieldValues(model, data);
        // 构建插入sql添加数据
        SqlBuilder sqlBuilder = new SqlBuilder().insertInto(model.getModel().getTableName(),
                fieldValues.keySet(), fieldValues.values());
        sqlBuilder.execInsert();
    }

    @Override
    public void updateModelData(Long modelId, Map<String, Object> data) {
        MetaModel model = this.modelService.getMetaModel(modelId);

        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getModel().getOwnerType());
        final Map<String, String> fieldValues = parseFieldValues(model, data);
        fieldValues.remove("create_time");

        List<MetaModelField> primaryKeys = mmt.getFixedFields().stream()
                .filter(MetaModelField::isPrimaryKey).toList();
        // 移除可能存在的主键字段值
        primaryKeys.forEach(f -> fieldValues.remove(f.getFieldName()));
        // 更新数据
        SqlBuilder sqlBuilder = new SqlBuilder().update(model.getModel().getTableName());
        fieldValues.forEach(sqlBuilder::set);
        sqlBuilder.where();
        for (int i = 0; i < primaryKeys.size(); i++) {
            if (i > 0) {
                sqlBuilder.and();
            }
            MetaModelField pkField = primaryKeys.get(i);
            Object fieldValue = data.get(pkField.getCode());
            if (Objects.isNull(fieldValue)) {
                throw new RuntimeException("Meta model primary key `" + pkField.getCode() + "` value cannot be null.");
            }
            sqlBuilder.eq(pkField.getFieldName(), fieldValue);
        }
        sqlBuilder.executeUpdate();
    }

    private Map<String, String> parseFieldValues(MetaModel model, Map<String, Object> data) {
        final Map<String, String> fieldValues = new HashMap<>();
        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getModel().getOwnerType());
        // 固定字段
        mmt.getFixedFields().forEach(f -> {
            Object value = data.get(f.getCode());
            this.validateFieldValue(f.getName(), value, f.getValidations());
            fieldValues.put(f.getFieldName(), value.toString());
        });
        // 自定义字段
        model.getFields().forEach(field -> {
            Object fieldValue = data.get(field.getCode());
            // Long, Double, Date, String, String[], Object[]
            IMetaControlType controlType = getControlType(field.getControlType());
            if (Objects.nonNull(fieldValue)) {
                fieldValue = controlType.valueAsString(fieldValue);
            }
            if (Objects.isNull(fieldValue) || fieldValue.toString().isBlank()) {
                fieldValue = StringUtils.isBlank(field.getDefaultValue()) ? null : field.getDefaultValue();
            }
            // 校验
            this.validateFieldValue(field.getName(), fieldValue, field.getValidations());
            fieldValues.put(field.getFieldName(), Objects.isNull(fieldValue) ? null : fieldValue.toString());
        });
        return fieldValues;
    }

    private void validateFieldValue(String fieldName, Object fieldValue, List<Map<String, Object>> validations) {
        if (StrUtils.isNotEmpty(validations)) {
            for (Map<String, Object> validation : validations) {
                IMetaFieldValidation fieldValidation = this.getFieldValidation(MapUtils.getString(validation, "type"));
                boolean validate = fieldValidation.validate(fieldValue, validation);
                Assert.isTrue(validate, () -> new RuntimeException(fieldValidation.getErrorMessage(fieldName)));
            }
        }
    }

    @Override
    public void deleteModelDataByPkValue(Long modelId, List<Map<String, String>> pkValues) {
        MetaModel model = this.modelService.getMetaModel(modelId);

        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getModel().getOwnerType());

        List<MetaModelField> primaryKeys = mmt.getFixedFields().stream()
                .filter(MetaModelField::isPrimaryKey).toList();

        pkValues.forEach(pkValue -> {
            SqlBuilder sqlBuilder = new SqlBuilder().delete().from(model.getModel().getTableName()).where();
            for (int i = 0; i < primaryKeys.size(); i++) {
                if (i > 0) {
                    sqlBuilder.and();
                }
                MetaModelField pkField = primaryKeys.get(i);
                String fieldValue = pkValue.get(pkField.getCode());
                if (Objects.isNull(fieldValue)) {
                    throw new RuntimeException("Primary key `" + pkField.getCode() + "` cannot be null!");
                }
                sqlBuilder.eq(pkField.getFieldName(), fieldValue);
            }
            sqlBuilder.executeDelete();
        });
    }


    @Override
    public Map<String, Object> getModelDataByPkValue(Long modelId, Map<String, Object> pkValues) {
        MetaModel model = modelService.getMetaModel(modelId);

        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getModel().getOwnerType());

        List<MetaModelField> primaryKeys = mmt.getFixedFields().stream()
                .filter(MetaModelField::isPrimaryKey).toList();
        Object[] args = primaryKeys.stream().map(f -> pkValues.get(f.getCode())).toArray(Object[]::new);
        if (ObjectUtils.isAnyNull(args)) {
            return Map.of();
        }
        SqlBuilder sqlBuilder = new SqlBuilder().selectAll().from(model.getModel().getTableName()).where();
        for (int i = 0; i < primaryKeys.size(); i++) {
            if (i > 0) {
                sqlBuilder.and();
            }
            MetaModelField pkField = primaryKeys.get(i);
            sqlBuilder.eq(pkField.getFieldName(), pkValues.get(pkField.getCode()));
        }
        Map<String, Object> map = sqlBuilder.selectOne();
        Map<String, Object> dataMap = new HashMap<>();
        if (map == null) {
            model.getFields().forEach(f -> {
                dataMap.put(f.getCode(), getControlType(f.getControlType()).stringAsValue(StringUtils.EMPTY));
            });
        }
        if (map == null) {
            return dataMap;
        }
        // 固定字段
        mmt.getFixedFields().forEach(f -> {
            Object v = map.get(f.getFieldName());
            dataMap.put(f.getCode(), v);
        });
        // 自定义字段
        model.getFields().forEach(f -> {
            Object v = map.get(f.getFieldName());
            IMetaControlType controlType = getControlType(f.getControlType());
            Object objectV = controlType.stringAsValue(ObjectUtils.nonNullOrElseAsString(v, Object::toString));
            dataMap.put(f.getCode(), objectV);
        });
        return dataMap;
    }

    //@Override
    //public List<Map<String, Object>> selectModelDataList(Long modelId, Consumer<SqlBuilder> consumer) {
    //    MetaModel model = this.modelService.getMetaModel(modelId);
    //    Map<String, String> fieldNameToCode = model.getFields().stream()
    //            .collect(Collectors.toMap(MetaModelField::getFieldName, MetaModelField::getCode));
    //    IMetaModelType mmt = ModelUtils.getMetaModelType(model.getModel().getOwnerType());
    //    mmt.getFixedFields().forEach(f -> fieldNameToCode.put(f.getFieldName(), f.getCode()));
    //
    //    SqlBuilder sqlBuilder = new SqlBuilder().selectAll().from(model.getModel().getTableName())
    //            .where().eq(IMetaModelType.MODEL_ID_FIELD_NAME, model.getModel().getModelId());
    //    consumer.accept(sqlBuilder);
    //
    //    return sqlBuilder.selectList().stream().map(data -> {
    //        Map<String, Object> map = new HashMap<>();
    //        data.forEach((key, value) -> map.put(fieldNameToCode.get(key), value));
    //        return map;
    //    }).toList();
    //}
    //
    @Override
    public IPage<Map<String, Object>> selectModelDataPage(Long modelId, IPage<Map<String, Object>> page,
                                                          Consumer<SqlBuilder> consumer) {
        MetaModel model = this.modelService.getMetaModel(modelId);
        Map<String, String> fieldNameToCode = model.getFields().stream()
                .collect(Collectors.toMap(MetaModelField::getFieldName, MetaModelField::getCode));
        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getModel().getOwnerType());
        mmt.getFixedFields().forEach(f -> fieldNameToCode.put(f.getFieldName(), f.getCode()));

        SqlBuilder sqlBuilder = new SqlBuilder().selectAll().from(model.getModel().getTableName())
                .where().eq(IMetaModelType.MODEL_ID_FIELD_NAME, model.getModel().getId());
        consumer.accept(sqlBuilder);

        IPage<Map<String, Object>> pageData = sqlBuilder.selectPage(page);
        List<Map<String, Object>> list = pageData.getRecords().stream().map(data -> {
            Map<String, Object> map = new HashMap<>();
            data.forEach((key, value) -> {
                String mappedKey = fieldNameToCode.get(key);
                if (mappedKey != null) {
                    map.put(mappedKey, value);
                }
            });
            return map;
        }).toList();
        pageData.setRecords(list);
        return pageData;
    }
}
