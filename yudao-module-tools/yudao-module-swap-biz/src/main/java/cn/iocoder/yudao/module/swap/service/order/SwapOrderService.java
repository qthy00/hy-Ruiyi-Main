package cn.iocoder.yudao.module.swap.service.order;

import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderPageReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * Swap交易订单 Service 接口
 *
 * @author Lilia
 */
public interface SwapOrderService {

    /**
     * 创建Swap交易订单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOrder(@Valid SwapOrderSaveReqVO createReqVO);

    /**
     * 更新Swap交易订单
     *
     * @param updateReqVO 更新信息
     */
    void updateOrder(@Valid SwapOrderSaveReqVO updateReqVO);

    /**
     * 删除Swap交易订单
     *
     * @param id 编号
     */
    void deleteOrder(Long id);

    /**
     * 获得Swap交易订单
     *
     * @param id 编号
     * @return Swap交易订单
     */
    SwapOrderDO getOrder(Long id);
    SwapOrderDO getOrder(Long userId, Long id);

    /**
     * 获得Swap交易订单分页
     *
     * @param pageReqVO 分页查询
     * @return Swap交易订单分页
     */
    PageResult<SwapOrderDO> getOrderPage(SwapOrderPageReqVO pageReqVO);

    PageResult<SwapOrderDO> getOrderPageByUserId(@Valid AppSwapOrderPageReqVO pageReqVO);


}