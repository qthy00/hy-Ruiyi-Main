package cn.iocoder.yudao.module.cms.service.model;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelfield.CmsModelFieldDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.model.CmsModelMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.modelfield.CmsModelFieldMapper;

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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createModel(CmsModelSaveReqVO createReqVO) {
        // 插入
        CmsModelDO model = BeanUtils.toBean(createReqVO, CmsModelDO.class);
        modelMapper.insert(model);

        // 插入子表
        createModelFieldList(model.getId(), createReqVO.getModelFields());
        // 返回
        return model.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateModel(CmsModelSaveReqVO updateReqVO) {
        // 校验存在
        validateModelExists(updateReqVO.getId());
        // 更新
        CmsModelDO updateObj = BeanUtils.toBean(updateReqVO, CmsModelDO.class);
        modelMapper.updateById(updateObj);

        // 更新子表
        updateModelFieldList(updateReqVO.getId(), updateReqVO.getModelFields());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteModel(Long id) {
        // 校验存在
        validateModelExists(id);
        // 删除
        modelMapper.deleteById(id);

        // 删除子表
        deleteModelFieldByModelId(id);
    }

    private void validateModelExists(Long id) {
        if (modelMapper.selectById(id) == null) {
            throw exception(MODEL_NOT_EXISTS);
        }
    }

    @Override
    public CmsModelDO getModel(Long id) {
        return modelMapper.selectById(id);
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

}