package cn.iocoder.yudao.module.swap.api.order;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateRespDTO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderUpdateService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/15 10:36
 **/
@Service
public class SwapOrderApiImpl implements SwapOrderApi{


    @Resource
    private SwapOrderUpdateService swapOrderUpdateService;


    @Override
    public SwapOrderCreateRespDTO createOrder(SwapOrderCreateDTO createDTO) {

        SwapOrderDO order = swapOrderUpdateService.createOrder(createDTO.getUserId(),
                BeanUtils.toBean(createDTO, AppSwapOrderCreateReqVO.class));
        return new SwapOrderCreateRespDTO().setId(order.getId()).setPayOrderId(order.getPayOrderId());

    }
}
