package cn.iocoder.yudao.module.swap.service.aftersale;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.controller.admin.aftersalelog.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersalelog.SwapAfterSaleLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.aftersalelog.SwapAfterSaleLogMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * Swap售后订单日志 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapAfterSaleLogServiceImpl implements SwapAfterSaleLogService {

    @Resource
    private SwapAfterSaleLogMapper swapAfterSaleLogMapper;

    @Override
    public Long createAfterSaleLog(SwapAfterSaleLogSaveReqVO createReqVO) {
        // 插入
        SwapAfterSaleLogDO afterSaleLog = BeanUtils.toBean(createReqVO, SwapAfterSaleLogDO.class);
        swapAfterSaleLogMapper.insert(afterSaleLog);
        // 返回
        return afterSaleLog.getId();
    }

    @Override
    public void updateAfterSaleLog(SwapAfterSaleLogSaveReqVO updateReqVO) {
        // 校验存在
        validateAfterSaleLogExists(updateReqVO.getId());
        // 更新
        SwapAfterSaleLogDO updateObj = BeanUtils.toBean(updateReqVO, SwapAfterSaleLogDO.class);
        swapAfterSaleLogMapper.updateById(updateObj);
    }

    @Override
    public void deleteAfterSaleLog(Long id) {
        // 校验存在
        validateAfterSaleLogExists(id);
        // 删除
        swapAfterSaleLogMapper.deleteById(id);
    }

    private void validateAfterSaleLogExists(Long id) {
        if (swapAfterSaleLogMapper.selectById(id) == null) {
            throw exception(AFTER_SALE_LOG_NOT_EXISTS);
        }
    }

    @Override
    public SwapAfterSaleLogDO getAfterSaleLog(Long id) {
        return swapAfterSaleLogMapper.selectById(id);
    }

    @Override
    public PageResult<SwapAfterSaleLogDO> getAfterSaleLogPage(SwapAfterSaleLogPageReqVO pageReqVO) {
        return swapAfterSaleLogMapper.selectPage(pageReqVO);
    }

}