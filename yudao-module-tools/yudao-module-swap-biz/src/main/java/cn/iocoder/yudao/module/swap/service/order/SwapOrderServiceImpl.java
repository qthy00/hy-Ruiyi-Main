package cn.iocoder.yudao.module.swap.service.order;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.order.SwapOrderMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * Swap交易订单 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapOrderServiceImpl implements SwapOrderService {

    @Resource
    private SwapOrderMapper orderMapper;

    @Override
    public Long createOrder(SwapOrderSaveReqVO createReqVO) {
        // 插入
        SwapOrderDO order = BeanUtils.toBean(createReqVO, SwapOrderDO.class);
        orderMapper.insert(order);
        // 返回
        return order.getId();
    }

    @Override
    public void updateOrder(SwapOrderSaveReqVO updateReqVO) {
        // 校验存在
        validateOrderExists(updateReqVO.getId());
        // 更新
        SwapOrderDO updateObj = BeanUtils.toBean(updateReqVO, SwapOrderDO.class);
        orderMapper.updateById(updateObj);
    }

    @Override
    public void deleteOrder(Long id) {
        // 校验存在
        validateOrderExists(id);
        // 删除
        orderMapper.deleteById(id);
    }

    private void validateOrderExists(Long id) {
        if (orderMapper.selectById(id) == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
    }

    @Override
    public SwapOrderDO getOrder(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public PageResult<SwapOrderDO> getOrderPage(SwapOrderPageReqVO pageReqVO) {
        return orderMapper.selectPage(pageReqVO);
    }

}