package cn.iocoder.yudao.module.swap.service.order;

import java.util.*;

import cn.iocoder.yudao.module.swap.service.order.bo.SwapOrderLogCreateReqBO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.orderlog.SwapOrderLogDO;

/**
 * Swap交易订单日志 Service 接口
 *
 * @author Lilia
 */
public interface SwapOrderLogService {

    /**
     * 创建Swap交易订单日志
     *
     * @param createReqVO 创建信息
     */
    void createOrderLog(@Valid SwapOrderLogCreateReqBO createReqVO);


    List<SwapOrderLogDO> getOrderLogListByOrderId(Long orderId);
}