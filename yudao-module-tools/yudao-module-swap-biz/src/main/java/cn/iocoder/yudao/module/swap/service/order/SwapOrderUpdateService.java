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

    SwapOrderDO createOrder(Long loginUserId, AppSwapOrderCreateReqVO createReqVO);

    void updateOrderPaid(Long orderId, @NotNull(message = "支付订单编号不能为空") Long payOrderId);
}
