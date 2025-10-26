package cn.iocoder.yudao.module.swap.api.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateRespDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderPageDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderPageRespDTO;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.SwapOrderPageReqVO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderService;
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


    @Resource
    private SwapOrderService swapOrderService;



    @Override
    public SwapOrderCreateRespDTO createOrder(SwapOrderCreateDTO createDTO) {

        SwapOrderDO order = swapOrderUpdateService.createOrder(BeanUtils.toBean(createDTO, AppSwapOrderCreateReqVO.class));
        return new SwapOrderCreateRespDTO().setId(order.getId()).setPayOrderId(order.getPayOrderId());

    }

    @Override
    public PageResult<SwapOrderPageRespDTO> getOrderPage(SwapOrderPageDTO pageReqVO) {
        PageResult<SwapOrderDO> orderPage = swapOrderService.getOrderPage(BeanUtils.toBean(pageReqVO, SwapOrderPageReqVO.class));
        if (CollUtil.isEmpty(orderPage.getList())) {
            return PageResult.empty();
        }
        return BeanUtils.toBean(orderPage, SwapOrderPageRespDTO.class);
    }
}
