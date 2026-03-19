package cn.iocoder.yudao.module.swap.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.SwapOrderPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.SwapOrderSaveReqVO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderPageReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import jakarta.validation.Valid;

/**
 * Swap交易订单 Service 接口
 *
 * @author Lilia
 */
public interface SwapOrderService {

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