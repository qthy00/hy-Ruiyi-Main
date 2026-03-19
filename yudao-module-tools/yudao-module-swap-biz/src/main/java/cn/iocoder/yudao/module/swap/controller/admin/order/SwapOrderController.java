package cn.iocoder.yudao.module.swap.controller.admin.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.dal.dataobject.orderlog.SwapOrderLogDO;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderLogService;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderService;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderUpdateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - Swap交易订单")
@RestController
@RequestMapping("/swap/order")
@Validated
public class SwapOrderController {

    @Resource
    private SwapOrderService orderService;

    @Resource
    private SwapOrderUpdateService swapOrderUpdateService;

    @Resource
    private SwapOrderLogService swapOrderLogService;

    @Resource
    private MemberUserApi memberUserApi;


    @GetMapping("/page")
    @Operation(summary = "获得Swap交易订单分页")
    @PreAuthorize("@ss.hasPermission('swap:order:query')")
    public CommonResult<PageResult<SwapOrderRespVO>> getOrderPage(@Valid SwapOrderPageReqVO pageReqVO) {
        // 查询订单
        pageReqVO.setUserType(UserTypeEnum.MEMBER.getValue());
        PageResult<SwapOrderDO> pageResult = orderService.getOrderPage(pageReqVO);
        List<SwapOrderDO> list = pageResult.getList();
        if (CollUtil.isEmpty(list)) {
            return success(PageResult.empty());
        }
        // 获取用户信息
        Set<Long> userIds = pageResult.getList().stream().map(SwapOrderDO::getUserId).collect(Collectors.toSet());
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(userIds);
        // 组合结果
        List<SwapOrderRespVO> voList = BeanUtils.toBean(pageResult.getList(), SwapOrderRespVO.class);
        voList.forEach(vo -> {
            MemberUserRespDTO user = userMap.get(vo.getUserId());
            vo.setUserNickname(user == null ? null : user.getNickname());
        });


        return success(new PageResult<>(voList, pageResult.getTotal()));
    }


    @GetMapping("/get-detail")
    @Operation(summary = "获得Swap交易订单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('swap:order:query')")
    public CommonResult<SwapOrderDetailRespVO> getOrderDetail(@RequestParam("id") Long id) {
        SwapOrderDO order = orderService.getOrder(id);
        if (order == null) {
            return success(null);
        }
        MemberUserRespDTO user = memberUserApi.getUser(order.getUserId());
        List<SwapOrderLogDO> orderLogs = swapOrderLogService.getOrderLogListByOrderId(id);
        SwapOrderDetailRespVO respVO = BeanUtils.toBean(order, SwapOrderDetailRespVO.class);
        respVO.setUserNickname(user.getNickname());
        respVO.setLogs(BeanUtils.toBean(orderLogs, SwapOrderDetailRespVO.OrderLog.class));
        return success(respVO);
    }


    @PutMapping("/update-remark")
    @Operation(summary = "订单备注")
    @PreAuthorize("@ss.hasPermission('swap:order:update')")
    public CommonResult<Boolean> updateOrderRemark(@RequestBody SwapOrderRemarkReqVO reqVO) {
        swapOrderUpdateService.updateOrderRemark(reqVO);
        return success(true);
    }

    @PutMapping("/update-price")
    @Operation(summary = "订单调价")
    @PreAuthorize("@ss.hasPermission('swap:order:update')")
    public CommonResult<Boolean> updateOrderPrice(@RequestBody SwapOrderUpdatePriceReqVO reqVO) {
        swapOrderUpdateService.updateOrderPrice(reqVO);
        return success(true);
    }


    @PutMapping("/update")
    @Operation(summary = "更新Swap交易订单")
    @PreAuthorize("@ss.hasPermission('swap:order:update')")
    public CommonResult<Boolean> updateOrder(@Valid @RequestBody SwapOrderSaveReqVO updateReqVO) {
        orderService.updateOrder(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除Swap交易订单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('swap:order:delete')")
    public CommonResult<Boolean> deleteOrder(@RequestParam("id") Long id) {
        orderService.deleteOrder(id);
        return success(true);
    }




}