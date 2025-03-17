package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dto.MetaModel;
import cn.iocoder.yudao.module.cms.dal.dto.MetaModelField;
import cn.iocoder.yudao.module.cms.dal.mysql.model.CmsModelFieldMapper;
import cn.iocoder.yudao.module.cms.dal.redis.ModelDAO;
import cn.iocoder.yudao.module.cms.service.model.CmsModelService;
import cn.iocoder.yudao.module.cms.service.model.IMetaModelType;
import cn.iocoder.yudao.module.cms.utils.ModelUtils;
import cn.iocoder.yudao.module.infra.api.db.DatabaseApi;
import cn.iocoder.yudao.module.infra.api.db.dto.DBTableColumnVO;
import cn.iocoder.yudao.module.infra.api.db.dto.DatabaseTableVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.model.CmsModelMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 内容模型 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsModelServiceImpl implements CmsModelService {

    @Resource
    private CmsModelMapper modelMapper;

    @Resource
    private CmsModelFieldMapper modelFieldMapper;

    //@Resource
    //private IModelDataService modelDataService;
    //
    ////@Resource
    ////private Map<String, IMetaControlType> controlTypeMap;

    @Resource
    private DatabaseApi databaseApi;

    @Resource
    private ModelDAO modelDAO;


    @Override
    public MetaModel getMetaModel(Long modelId) {
        MetaModel model = modelDAO.get(modelId);
        if(model == null){
            CmsModelDO cmsModel = getModel(modelId);
            if (cmsModel != null) {
                List<CmsModelFieldDO> fields = modelFieldMapper.selectListByModelId(modelId);
                List<MetaModelField> fieldList = BeanUtils.toBean(fields, MetaModelField.class);
                model = new MetaModel();
                model.setModel(cmsModel);
                model.setFields(fieldList);
            }else{
                throw exception(MODEL_NOT_EXISTS);
            }
        }
        return model;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createModel(CmsModelSaveReqVO createReqVO, Long siteId) {
        String type = CmsExtendMetaModelType.TYPE;
        // 插入模型
        CmsModelDO model = BeanUtils.toBean(createReqVO, CmsModelDO.class);
        model.setOwnerType(type);
        model.setOwnerId(String.valueOf(siteId));
        IMetaModelType mmt = ModelUtils.getMetaModelType(type);
        // 设置表名，优先使用模型中的表名，若为空则使用默认表名
        if(model.getTableName().isEmpty()){
            model.setTableName(mmt.getDefaultTable());
        }
        // 提取常用变量以提高性能和可读性
        String tableName = model.getTableName();
        String defaultTable = mmt.getDefaultTable();
        // 检查自定义表是否存在
        if(!tableName.equalsIgnoreCase(defaultTable)){
            Long configId = databaseApi.getMasterDataSourceConfigId();
            DatabaseTableVO table = databaseApi.getTableByName(configId, tableName);
            if (table == null) {
                throw exception(MODEL_META_TABLE_NOT_EXISTS, tableName);
            }
        }
        modelMapper.insert(model);

        // 提前计算固定字段列表，避免重复计算
        Long modelId = model.getId();
        List<String> fixedFields = mmt.getFixedFields().stream().map(MetaModelField::getFieldName).toList();
        // 处理自定义表，初始化非固定字段
        if (!defaultTable.equalsIgnoreCase(tableName)) {
            Long configId = databaseApi.getMasterDataSourceConfigId();
            DatabaseTableVO table = databaseApi.getTableByName(configId,tableName);
            if (table != null) {
                List<DBTableColumnVO> fields = table.getFields();
                for (DBTableColumnVO field : fields) {
                    String columnName = field.getColumnName();
                    if (!fixedFields.contains(field.getColumnName())) {
                        CmsModelFieldDO modelField = new CmsModelFieldDO();
                        modelField.setModelId(modelId);
                        modelField.setName(StrUtils.firstNotBlankStr(field.getColumnComment(), columnName));
                        modelField.setCode(columnName);
                        modelField.setFieldName(columnName);
                        modelField.setControlType(MetaControlType_Input.TYPE);
                        modelField.setDefaultValue(field.getDefaultValue());
                        modelFieldMapper.insert(modelField);
                    }
                }
            }
        }

        // 返回
        return modelId;
    }

    @Override
    public void createModel(CmsModelDO createReqVO) {
        modelMapper.insert(createReqVO);
    }

    @Override
    public void updateModel(CmsModelSaveReqVO updateReqVO) {
        // 校验存在
        validateModelExists(updateReqVO.getId());
        // 更新
        CmsModelDO updateObj = BeanUtils.toBean(updateReqVO, CmsModelDO.class);
        modelMapper.updateById(updateObj);
    }

    @Override
    public void updateModel(CmsModelDO updateReqVO) {
        modelMapper.updateById(updateReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteModel(Long id) {
        MetaModel model = getMetaModel(id);
        if(model != null){
            // 移除模型数据
            modelMapper.deleteById(id);
            // 移除模型字段数据
            deleteModelFieldByModelId(id);
            // 移除模型数据表数据
            modelMapper.deleteMetaData(model.getModel().getTableName(),id);
            // 清理缓存
            modelDAO.delete(id);
        }
    }

    private void validateModelExists(Long id) {
        if (modelMapper.selectById(id) == null) {
            throw exception(MODEL_NOT_EXISTS);
        }
    }

    @Override
    public CmsModelDO getModel(Long id) {
        CmsModelDO model = modelMapper.selectById(id);
        if (model == null) {
            throw exception(MODEL_NOT_EXISTS);
        }
        return model;
    }

    @Override
    public CmsModelRespVO getCmsModel(Long id) {
        CmsModelDO model = getModel(id);
        if(model != null){
            IMetaModelType mmt = ModelUtils.getMetaModelType(model.getOwnerType());
            model.setIsDefaultTable(mmt.getDefaultTable().equals(model.getTableName()));
        }
        return BeanUtils.toBean(model, CmsModelRespVO.class);
    }

    @Override
    public PageResult<CmsModelDO> getModelPage(CmsModelPageReqVO pageReqVO) {
        return modelMapper.selectPage(pageReqVO);
    }

    // ==================== 子表（内容模型字段） ====================

    @Override
    public List<CmsModelFieldDO> getModelFieldListByModelId(Long modelId) {
        return modelFieldMapper.selectListByModelId(modelId);
    }

    @Override
    public List<String> listModelDataTables(String type) {
        IMetaModelType mmt = ModelUtils.getMetaModelType(type);
        List<String> list = new ArrayList<>();
        // 数据表
        Long configId = databaseApi.getMasterDataSourceConfigId();
        databaseApi.getTableList0(configId).forEach(t -> {
            if (t.getName().startsWith(mmt.getTableNamePrefix())) {
                list.add(t.getName());
            }
        });
        return list;
    }

    @Override
    public List<String> listModelTableFields(CmsModelRespVO model) {
        IMetaModelType mmt = ModelUtils.getMetaModelType(model.getOwnerType());
        String tableName = model.getTableName();
        if (tableName.equals(mmt.getDefaultTable())) {
            return new ArrayList<>();
        }
        Long configId = databaseApi.getMasterDataSourceConfigId();
        DatabaseTableVO table = databaseApi.getTableByName(configId, tableName);
        if (table == null) {
            return List.of();
        }
        return table.getFields().stream().map(DBTableColumnVO::getColumnName).toList();
    }

    @Override
    public List<CmsModelDO> getModelOptions(CmsModelPageReqVO pageReqVO) {
        return modelMapper.selectList(pageReqVO);
    }


    private void createModelFieldList(Long modelId, List<CmsModelFieldDO> list) {
        list.forEach(o -> o.setModelId(modelId));
        modelFieldMapper.insertBatch(list);
    }

    private void updateModelFieldList(Long modelId, List<CmsModelFieldDO> list) {
        deleteModelFieldByModelId(modelId);
		list.forEach(o -> o.setId(null).setUpdater(null).setUpdateTime(null)); // 解决更新情况下：1）id 冲突；2）updateTime 不更新
        createModelFieldList(modelId, list);
    }

    private void deleteModelFieldByModelId(Long modelId) {
        modelFieldMapper.deleteByModelId(modelId);
    }


    @Override
    public List<CmsModelDataRespVO> getModelData(Long modelId, String dataType, Long dataId) {
        MetaModel metaModel = getMetaModel(modelId);
        if (Objects.isNull(metaModel)) {
            return List.of();
        }

        //Map<String, Object> data = modelDataService.getModelDataByPkValue(modelId,
        //        Map.of(
        //                CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
        //                CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), dataType,
        //                CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
        //        ));

        List<CmsModelDataRespVO> list = new ArrayList<>();
        //metaModel.getFields().forEach(f -> {
        //    Object fv = data.get(f.getCode());
        //    if(Objects.isNull(fv) || fv.toString().isEmpty()) {
        //        fv = f.getDefaultValue();
        //    }
        //    CmsModelDataRespVO dto = new CmsModelDataRespVO();
        //    dto.setLabel(f.getName());
        //    dto.setFieldName(IMetaModelType.DATA_FIELD_PREFIX + f.getCode());
        //    dto.setControlType(f.getControlType());
        //    dto.setFieldType(f.getFieldType());
        //    dto.setValidations(f.getValidations());
        //    dto.setOptions(ModelUtils.getOptions(f.getOptions()));
        //    dto.setValue(fv);
        //
        //    IMetaControlType controlType = controlTypeMap.get(IMetaControlType.BEAN_PREFIX + f.getControlType());
        //    Object objectV = controlType.stringAsValue(Objects.isNull(dto.getValue()) ? "" : dto.getValue().toString());
        //    dto.setValue(objectV);
        //    list.add(dto);
        //});
        return list;
    }

    @Override
    public List<CmsModelDO> selectListInModelIds(Set<String> modelIdStrings) {
        return modelMapper.selectList(new LambdaQueryWrapperX<CmsModelDO>()
                .in(CmsModelDO::getId, modelIdStrings));
    }

    @Override
    public Long selectCountByCode(String code) {
        return modelMapper.selectCount(CmsModelDO::getCode ,code);
    }

    @Override
    public void clearCache(Long id) {
        modelDAO.delete(id);
    }

}