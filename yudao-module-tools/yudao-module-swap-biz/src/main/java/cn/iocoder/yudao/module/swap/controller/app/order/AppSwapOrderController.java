package cn.iocoder.yudao.module.swap.controller.app.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.pay.api.notify.dto.PayOrderNotifyReqDTO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderService;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderUpdateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 16:49
 **/

@Tag(name = "用户 App - swap交易订单")
@RestController
@RequestMapping("/swap/order")
@Validated
@Slf4j
public class AppSwapOrderController {


    @Resource
    private SwapOrderService orderService;

    @Resource
    private SwapOrderUpdateService swapOrderUpdateService;

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public CommonResult<AppSwapOrderCreateRespVO> createOrder(@Valid @RequestBody AppSwapOrderCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        createReqVO.setUserId(userId);
        SwapOrderDO order = swapOrderUpdateService.createOrder(createReqVO);

        return success(new AppSwapOrderCreateRespVO()
                .setId(order.getId())
                .setPayOrderId(order.getPayOrderId()));
    }


    @PostMapping("/update-paid")
    @Operation(summary = "更新订单为已支付") // 由 pay-module 支付服务，进行回调，可见 PayNotifyJob
    @PermitAll
    public CommonResult<Boolean> updateOrderPaid(@RequestBody PayOrderNotifyReqDTO notifyReqDTO) {
        swapOrderUpdateService.updateOrderPaid(Long.valueOf(notifyReqDTO.getMerchantOrderId()),
                notifyReqDTO.getPayOrderId());

        return success(true);
    }





}
