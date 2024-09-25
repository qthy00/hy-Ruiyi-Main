package cn.iocoder.yudao.module.cms.service.modelrecord;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.modelrecord.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelrecord.ModelRecordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.modelrecord.ModelRecordMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 信息内容数据表记录 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class ModelRecordServiceImpl implements ModelRecordService {

    @Resource
    private ModelRecordMapper modelRecordMapper;

    @Override
    public Integer createModelRecord(ModelRecordSaveReqVO createReqVO) {
        // 插入
        ModelRecordDO modelRecord = BeanUtils.toBean(createReqVO, ModelRecordDO.class);
        modelRecordMapper.insert(modelRecord);
        // 返回
        return modelRecord.getId();
    }

    @Override
    public void updateModelRecord(ModelRecordSaveReqVO updateReqVO) {
        // 校验存在
        validateModelRecordExists(updateReqVO.getId());
        // 更新
        ModelRecordDO updateObj = BeanUtils.toBean(updateReqVO, ModelRecordDO.class);
        modelRecordMapper.updateById(updateObj);
    }

    @Override
    public void deleteModelRecord(Integer id) {
        // 校验存在
        validateModelRecordExists(id);
        // 删除
        modelRecordMapper.deleteById(id);
    }

    private void validateModelRecordExists(Integer id) {
        if (modelRecordMapper.selectById(id) == null) {
            throw exception(MODEL_RECORD_NOT_EXISTS);
        }
    }

    @Override
    public ModelRecordDO getModelRecord(Integer id) {
        return modelRecordMapper.selectById(id);
    }

    @Override
    public PageResult<ModelRecordDO> getModelRecordPage(ModelRecordPageReqVO pageReqVO) {
        return modelRecordMapper.selectPage(pageReqVO);
    }

}