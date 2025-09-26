package cn.iocoder.yudao.module.activation.service.log;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.activation.controller.admin.log.vo.*;
import cn.iocoder.yudao.module.activation.dal.dataobject.log.ActivationLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.activation.dal.mysql.log.ActivationLogMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.activation.enums.ErrorCodeConstants.*;

/**
 * 激活码操作日志 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ActivationLogServiceImpl implements ActivationLogService {

    @Resource
    private ActivationLogMapper logMapper;

    @Override
    public Long createLog(ActivationLogSaveReqVO createReqVO) {
        // 插入
        ActivationLogDO log = BeanUtils.toBean(createReqVO, ActivationLogDO.class);
        logMapper.insert(log);

        // 返回
        return log.getId();
    }

    @Override
    public void updateLog(ActivationLogSaveReqVO updateReqVO) {
        // 校验存在
        validateLogExists(updateReqVO.getId());
        // 更新
        ActivationLogDO updateObj = BeanUtils.toBean(updateReqVO, ActivationLogDO.class);
        logMapper.updateById(updateObj);
    }

    @Override
    public void deleteLog(Long id) {
        // 校验存在
        validateLogExists(id);
        // 删除
        logMapper.deleteById(id);
    }

    @Override
        public void deleteLogListByIds(List<Long> ids) {
        // 删除
        logMapper.deleteByIds(ids);
        }


    private void validateLogExists(Long id) {
        if (logMapper.selectById(id) == null) {
            throw exception(ACTIVATION_LOG_NOT_EXISTS);
        }
    }

    @Override
    public ActivationLogDO getLog(Long id) {
        return logMapper.selectById(id);
    }

    @Override
    public PageResult<ActivationLogDO> getLogPage(ActivationLogPageReqVO pageReqVO) {
        return logMapper.selectPage(pageReqVO);
    }

}