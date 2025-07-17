package cn.iocoder.yudao.module.swap.api.order;

import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateRespDTO;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/15 10:31
 **/
public interface SwapOrderApi {

    SwapOrderCreateRespDTO createOrder(SwapOrderCreateDTO createDTO);
}
