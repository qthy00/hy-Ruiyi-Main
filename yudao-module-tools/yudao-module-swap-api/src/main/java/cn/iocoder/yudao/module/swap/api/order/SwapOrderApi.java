package cn.iocoder.yudao.module.swap.api.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateRespDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderPageDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderPageRespDTO;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/15 10:31
 **/
public interface SwapOrderApi {

    SwapOrderCreateRespDTO createOrder(SwapOrderCreateDTO createDTO);

    PageResult<SwapOrderPageRespDTO> getOrderPage(SwapOrderPageDTO pageReqVO);
}
