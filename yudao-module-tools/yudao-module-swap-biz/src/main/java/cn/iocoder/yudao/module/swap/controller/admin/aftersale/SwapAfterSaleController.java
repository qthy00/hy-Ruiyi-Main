package cn.iocoder.yudao.module.swap.controller.admin.aftersale;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.pay.api.notify.dto.PayRefundNotifyReqDTO;
import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.SwapAfterSaleDisagreeReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.SwapAfterSalePageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.SwapAfterSaleRespVO;
import cn.iocoder.yudao.module.swap.controller.admin.aftersalelog.vo.SwapAfterSaleLogRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersalelog.SwapAfterSaleLogDO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.service.aftersale.SwapAfterSaleLogService;
import cn.iocoder.yudao.module.swap.service.aftersale.SwapAfterSaleService;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 售后订单")
@RestController
@RequestMapping("/swap/after-sale")
@Validated
@Slf4j
public class SwapAfterSaleController {

    @Resource
    private SwapAfterSaleService swapAfterSaleService;

    @Resource
    private SwapOrderService orderService;

    @Resource
    private SwapAfterSaleLogService swapAfterSaleLogService;
    @Resource
    private MemberUserApi memberUserApi;


    @GetMapping("/page")
    @Operation(summary = "获得售后订单分页")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:query')")
    public CommonResult<PageResult<SwapAfterSaleRespVO>> getAfterSalePage(@Valid SwapAfterSalePageReqVO pageReqVO) {
        PageResult<SwapAfterSaleDO> pageResult = swapAfterSaleService.getAfterSalePage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty());
        }
        // 获取用户信息
        Set<Long> userIds = pageResult.getList().stream().map(SwapAfterSaleDO::getUserId).collect(Collectors.toSet());
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(userIds);
        // 组合结果
        List<SwapAfterSaleRespVO> voList = BeanUtils.toBean(pageResult.getList(), SwapAfterSaleRespVO.class);
        voList.forEach(vo -> {
            MemberUserRespDTO user = userMap.get(vo.getUserId());
            vo.setUserNickname(user.getNickname());
        });
        
        return success(new PageResult<>(voList, pageResult.getTotal()));
    }


    @GetMapping("/get-detail")
    @Operation(summary = "获得售后订单")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:query')")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<SwapAfterSaleRespVO> getAfterSale(@RequestParam("id") Long id) {
        SwapAfterSaleDO afterSale = swapAfterSaleService.getAfterSale(id);
        if (afterSale == null) {
            return success(null);
        }
        // 查询订单
        SwapOrderDO order = orderService.getOrder(afterSale.getOrderId());
        MemberUserRespDTO user = memberUserApi.getUser(order.getUserId());
        List<SwapAfterSaleLogDO> logs = swapAfterSaleLogService.getAfterSaleLogList(afterSale.getId());
        // 拼接数据
        SwapAfterSaleRespVO respVO = BeanUtils.toBean(afterSale, SwapAfterSaleRespVO.class);
        respVO.setUserNickname(user.getNickname());
        respVO.setOrder(order);
        respVO.setLogs(BeanUtils.toBean(logs, SwapAfterSaleLogRespVO.class));
        return success(respVO);
    }


    @PutMapping("/agree")
    @Operation(summary = "同意售后")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:audit')")
    @Parameter(name = "id", description = "售后编号", required = true, example = "1")
    public CommonResult<Boolean> agreeAfterSale(@RequestParam("id") Long id) {
        swapAfterSaleService.agreeAfterSale(getLoginUserId(), id);
        return success(true);
    }

    @PutMapping("/disagree")
    @Operation(summary = "拒绝售后")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:audit')")
    public CommonResult<Boolean> disagreeAfterSale(@RequestBody SwapAfterSaleDisagreeReqVO confirmReqVO) {
        swapAfterSaleService.disagreeAfterSale(getLoginUserId(), confirmReqVO);
        return success(true);
    }
    

    @PutMapping("/refund")
    @Operation(summary = "确认退款")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:refund')")
    @Parameter(name = "id", description = "售后编号", required = true, example = "1")
    public CommonResult<Boolean> refundAfterSale(@RequestParam("id") Long id) {
        swapAfterSaleService.refundAfterSale(getLoginUserId(), getClientIP(), id);
        return success(true);
    }

    @PostMapping("/update-refunded")
    @Operation(summary = "更新售后订单为已退款") // 由 pay-module 支付服务，进行回调，可见 PayNotifyJob
    @PermitAll // 无需登录，安全由 PayDemoOrderService 内部校验实现
    public CommonResult<Boolean> updateAfterRefund(@RequestBody PayRefundNotifyReqDTO notifyReqDTO) {
        // 目前业务逻辑，不需要做任何事情
        // 当然，退款会有小概率会失败的情况，可以监控失败状态，进行告警
        log.info("[updateAfterRefund][notifyReqDTO({})]", notifyReqDTO);
        return success(true);
    }


}