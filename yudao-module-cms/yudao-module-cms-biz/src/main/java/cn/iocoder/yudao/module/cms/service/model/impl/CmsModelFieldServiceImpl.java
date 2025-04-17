package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.collection.ArrayUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModelField;
import cn.iocoder.yudao.module.cms.dal.mysql.model.CmsModelFieldMapper;
import cn.iocoder.yudao.module.cms.dal.redis.ModelDAO;
import cn.iocoder.yudao.module.cms.service.model.CmsModelFieldService;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;
import cn.iocoder.yudao.module.cms.service.model.IMetaModelType;
import cn.iocoder.yudao.module.cms.utils.ModelUtils;
import cn.iocoder.yudao.module.infra.api.db.DatabaseApi;
import cn.iocoder.yudao.module.infra.api.db.dto.DatabaseTableVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.fixed.dict.MetaFieldType;


import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 内容模型字段 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsModelFieldServiceImpl implements CmsModelFieldService {

    @Resource
    private CmsModelFieldMapper modelFieldMapper;

    @Resource
    private CmsModelService cmsModelService;

    @Resource
    private MetaFieldType metaFieldType;

    @Resource
    private DatabaseApi databaseApi;

    @Resource
    private ModelDAO modelDAO;

    @Override
    public Long createModelField(CmsModelFieldSaveReqVO createReqVO) {
        Long modelId = createReqVO.getModelId();
        CmsModelDO model = cmsModelService.getModel(modelId);
        CmsModelFieldDO reqVO = BeanUtils.toBean(createReqVO, CmsModelFieldDO.class);

        boolean unique = checkFieldCodeUnique(reqVO);
        if(!unique){
            throw exception(MODEL_FIELD_CODE_DUPLICATE, model.getCode());
        }

        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getOwnerType());
        String tableName = model.getTableName();
        String defaultTable = mmt.getDefaultTable();
        boolean isDefaultTable = defaultTable.equals(tableName);
        String fieldType = reqVO.getFieldType();
        String[] usedFields = getUsedFields(model.getId(), fieldType, isDefaultTable);

        if (isDefaultTable) {
            checkFieldLimit(reqVO, fieldType, usedFields);
        } else {
            List<String> fixedFields = mmt.getFixedFields().stream().map(MetaModelField::getFieldName).toList();
            String fieldName = reqVO.getFieldName();
            if (fixedFields.contains(fieldName)) {
                throw exception(MODEL_FIELD_NAME_DUPLICATE, fieldName);
            }
            if (ArrayUtils.contains(fieldName, usedFields)) {
                throw exception(MODEL_FIELD_NAME_DUPLICATE,fieldName);
            }
            if (isTableContainsNotColumn(tableName, fieldName)) {
                throw exception(MODEL_DB_FIELD_NOT_EXISTS, fieldName);
            }
        }
        // 插入
        reqVO.setId(IdUtils.getSnowflakeId());
        modelFieldMapper.insert(reqVO);
        modelDAO.delete(modelId);
        // 返回
        return reqVO.getId();
    }

    @Override
    public void createModelField(CmsModelFieldDO createReqVO) {
        modelFieldMapper.insert(createReqVO);
    }

    @Override
    public void updateModelField(CmsModelFieldSaveReqVO updateReqVO) {
        // 校验存在
        CmsModelFieldDO modelField = getModelField(updateReqVO.getId());
        CmsModelFieldDO fieldDO = BeanUtils.toBean(updateReqVO, CmsModelFieldDO.class);

        boolean unique = checkFieldCodeUnique(fieldDO);
        if(!unique){
            throw exception(MODEL_FIELD_CODE_DUPLICATE, "code");
        }

        Long modelId = updateReqVO.getModelId();
        CmsModelDO model = cmsModelService.getModel(modelId);

        String oldFieldName = modelField.getFieldName();
        String oldFieldType = modelField.getFieldType();

        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getOwnerType());
        String tableName = model.getTableName();
        String defaultTable = mmt.getDefaultTable();
        boolean isDefaultTable = defaultTable.equals(tableName);
        String fieldType = fieldDO.getFieldType();
        String fieldName = fieldDO.getFieldName();
        String[] usedFields = getUsedFields(model.getId(), fieldType, isDefaultTable);
        if (isDefaultTable && !fieldType.equals(oldFieldType)) {
            // 字段种类变更，重新计算是否有可用字段
            checkFieldLimit(fieldDO, fieldType, usedFields);
        } else if (!isDefaultTable && !fieldName.equals(oldFieldName)) {
            List<String> fixedFields = mmt.getFixedFields().stream().map(MetaModelField::getFieldName).toList();
            if (fixedFields.contains(fieldName)) {
                throw exception(MODEL_FIELD_NAME_DUPLICATE, fieldName);
            }
            if (ArrayUtils.contains(fieldName, usedFields)) {
                throw exception(MODEL_FIELD_NAME_DUPLICATE,fieldName);
            }
            if (isTableContainsNotColumn(tableName, fieldName)) {
                throw exception(MODEL_DB_FIELD_NOT_EXISTS, fieldName);
            }
        }
        // 更新
        modelFieldMapper.updateById(fieldDO);
        modelDAO.delete(modelId);
    }

    private void checkFieldLimit(CmsModelFieldDO fieldDO, String fieldType, String[] usedFields) {
        int fieldTypeLimit = metaFieldType.getFieldTypeLimit(fieldType);
        if(fieldTypeLimit < usedFields.length){
            throw exception(MODEL_FIELD_TYPE_LIMIT);
        }

        for (int i = 1; i <= fieldTypeLimit; i++) {
            if (!ArrayUtils.contains(fieldType + i, usedFields)) {
                fieldDO.setFieldName(fieldType + i);
                break;
            }
        }
    }

    @Override
    public void deleteModelField(Long id) {
        // 校验存在
        CmsModelFieldDO modelField = getModelField(id);
        // 删除
        modelFieldMapper.deleteById(id);
        modelDAO.delete(modelField.getModelId());
    }

    /**
     * 校验字段编码是否已存在
     */
    private boolean checkFieldCodeUnique(CmsModelFieldDO dto) {
        LambdaQueryWrapper<CmsModelFieldDO> q = new LambdaQueryWrapper<CmsModelFieldDO>()
                .eq(CmsModelFieldDO::getModelId, dto.getModelId())
                .eq(CmsModelFieldDO::getCode, dto.getCode())
                .ne(dto.getId() != null && dto.getId() > 0, CmsModelFieldDO::getId, dto.getId());
        Long count = modelFieldMapper.selectCount(q);

        return count == 0;
    }

    /**
     * 获取指定模型已配置过的数据库字段名
     *
     * @param modelId 元数据模型ID
     * @param fieldType 字段类型
     * @param isDefaultTable 是否默认数据表
     */
    private String[] getUsedFields(Long modelId, String fieldType, boolean isDefaultTable) {
        LambdaQueryWrapper<CmsModelFieldDO> q = new LambdaQueryWrapper<CmsModelFieldDO>()
                .eq(CmsModelFieldDO::getModelId, modelId)
                .eq(isDefaultTable, CmsModelFieldDO::getFieldType, fieldType);

        List<CmsModelFieldDO> list = modelFieldMapper.selectList(q);
        return list.stream().map(CmsModelFieldDO::getFieldName).toArray(String[]::new);
    }


    /**
     * 判断指定表`tableName`是否含有指定字段`columnName`
     *
     * @param tableName 表名
     * @param columnName 字段名
     */
    private boolean isTableContainsNotColumn(String tableName, String columnName) {
        Long configId = databaseApi.getMasterDataSourceConfigId();
        DatabaseTableVO table = databaseApi.getTableByName(configId, tableName);
        if (table == null ) {
            return true;
        }
        return table.getFields().stream()
                .noneMatch(tc -> tc.getColumnName().equals(columnName));
    }


    private void validateModelFieldExists(Long id) {
        if (modelFieldMapper.selectById(id) == null) {
            throw exception(MODEL_FIELD_NOT_EXISTS);
        }
    }

    @Override
    public CmsModelFieldDO getModelField(Long id) {
        CmsModelFieldDO fieldDO = modelFieldMapper.selectById(id);
        if (fieldDO == null) {
            throw exception(MODEL_FIELD_NOT_EXISTS);
        }
        return fieldDO;
    }

    @Override
    public PageResult<CmsModelFieldDO> getModelFieldPage(CmsModelFieldPageReqVO pageReqVO) {
        return modelFieldMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsModelFieldDO> selectListInModelIds(Set<String> modelIdStrings) {
        return modelFieldMapper.selectList(new LambdaQueryWrapperX<CmsModelFieldDO>()
                .in(CmsModelFieldDO::getModelId, modelIdStrings));
    }

    @Override
    public List<CmsModelFieldDO> selectListByModelId(Long modelId) {
        return modelFieldMapper.selectListByModelId(modelId);
    }

}