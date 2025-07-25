package cn.iocoder.yudao.module.swap.controller.app.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.pay.api.notify.dto.PayOrderNotifyReqDTO;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.SwapOrderPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.SwapOrderRespVO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderStatusEnum;
import cn.iocoder.yudao.module.swap.framework.order.config.SwapOrderProperties;
import cn.iocoder.yudao.module.swap.service.aftersale.SwapAfterSaleService;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderService;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderUpdateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @Resource
    private SwapAfterSaleService afterSaleService;

    @Resource
    private CmsContentApi cmsContentApi;

    @Resource
    private SwapOrderProperties orderProperties;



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

    @GetMapping("/get-detail")
    @Operation(summary = "获得交易订单")
    @Parameters({
            @Parameter(name = "id", description = "交易订单编号"),
            @Parameter(name = "sync", description = "是否同步支付状态", example = "true")
    })
    public CommonResult<AppSwapOrderDetailRespVO> getOrderDetail(@RequestParam("id") Long id,
                                                                 @RequestParam(value = "sync", required = false) Boolean sync) {
        Long userId = getLoginUserId();
        // 1.1 查询订单
        SwapOrderDO order = orderService.getOrder(userId, id);
        if (order == null) {
            return success(null);
        }
        // 1.2 sync 仅在等待支付
        if (Boolean.TRUE.equals(sync)
                && SwapOrderStatusEnum.isUnpaid(order.getStatus()) && !order.getPayStatus()) {
            swapOrderUpdateService.syncOrderPayStatusQuietly(order.getId(), order.getPayOrderId());
            // 重新查询，因为同步后，可能会有变化
            order = orderService.getOrder(id);
        }
        //2.1 查询工具详情
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(order.getItemId());

        //2.2 查询售后详情
        SwapAfterSaleDO afterSale = afterSaleService.getAfterSaleByOrderId(order.getId());

        // 2.3 最终组合
        return success(AppSwapOrderDetailRespVO.newInstance(order, tool, afterSale, orderProperties));
    }


    @GetMapping("/page")
    @Operation(summary = "获得Swap交易订单分页")
    public CommonResult<PageResult<AppSwapOrderRespVO>> getOrderPage(@Valid AppSwapOrderPageReqVO pageReqVO) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setUserId(userId);
        pageReqVO.setSiteId(siteId);
        PageResult<SwapOrderDO> pageResult = orderService.getOrderPageByUserId(pageReqVO);


        return success(BeanUtils.toBean(pageResult, AppSwapOrderRespVO.class));
    }

    @DeleteMapping("/cancel")
    @Operation(summary = "取消交易订单")
    @Parameter(name = "id", description = "交易订单编号")
    public CommonResult<Boolean> cancelOrder(@RequestParam("id") Long id) {
        swapOrderUpdateService.cancelOrderByMember(getLoginUserId(), id);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除交易订单")
    @Parameter(name = "id", description = "交易订单编号")
    public CommonResult<Boolean> deleteOrder(@RequestParam("id") Long id) {
        swapOrderUpdateService.deleteOrder(getLoginUserId(), id);
        return success(true);
    }


}
