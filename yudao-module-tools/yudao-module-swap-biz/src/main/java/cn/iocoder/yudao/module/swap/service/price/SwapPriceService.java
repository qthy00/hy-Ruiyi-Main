package cn.iocoder.yudao.module.swap.service.price;


import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.service.price.bo.SwapPriceCalculateRespBO;
import jakarta.validation.Valid;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/15 10:08
 **/

public interface SwapPriceService {

    /**
     * 【订单】价格计算
     *
     * @param calculateReqDTO 计算信息
     * @return 计算结果
     */
    SwapPriceCalculateRespBO calculateOrderPrice(@Valid AppSwapOrderCreateReqVO calculateReqDTO);


}
