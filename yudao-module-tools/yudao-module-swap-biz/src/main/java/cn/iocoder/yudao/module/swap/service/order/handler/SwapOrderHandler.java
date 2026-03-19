package cn.iocoder.yudao.module.swap.service.order.handler;

import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;


/**
 * @author Lilia
 * @Description 订单活动特殊逻辑处理器 handler 接口
 * 提供订单生命周期钩子接口；订单创建前、订单创建后、订单支付后、订单取消
 * @date 2025/8/6 08:49 
 **/
public interface SwapOrderHandler {

    /**
     * 订单创建前
     *
     * @param order 订单
     */
    default void beforeOrderCreate(SwapOrderDO order) {}

    /**
     * 订单创建后
     *
     * @param order 订单
     */
    default void afterOrderCreate(SwapOrderDO order) {}

    /**
     * 支付订单后
     *
     * @param order 订单
     */
    default void afterPayOrder(SwapOrderDO order) {}

    /**
     * 订单取消后
     *
     * @param order 订单
     */
    default void afterCancelOrder(SwapOrderDO order) {}


}
