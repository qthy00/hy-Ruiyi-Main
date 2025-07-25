package cn.iocoder.yudao.module.swap.service.order;

import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import jakarta.validation.constraints.NotNull;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 16:56
 **/
public interface SwapOrderUpdateService {

    SwapOrderDO createOrder(AppSwapOrderCreateReqVO createReqVO);

    void updateOrderPaid(Long orderId, @NotNull(message = "支付订单编号不能为空") Long payOrderId);

    void syncOrderPayStatusQuietly(Long id, Long payOrderId);

    /**
     * 【会员】取消交易订单
     *
     * @param userId 用户编号
     * @param id     订单编号
     */
    void cancelOrderByMember(Long userId, Long id);

    int cancelOrderBySystem();

    /**
     * 【会员】删除订单
     *
     * @param userId 用户编号
     * @param id     订单编号
     */
    void deleteOrder(Long userId, Long id);

    void updateOrderWhenAfterSaleCreate(Long id, Long afterSaleId);

    /**
     * 当售后取消（用户取消、管理员驳回）后，更新交易订单项的售后状态
     *
     * @param id 交易订单项编号
     */
    void updateOrderItemWhenAfterSaleCancel(@NotNull Long id);
}
