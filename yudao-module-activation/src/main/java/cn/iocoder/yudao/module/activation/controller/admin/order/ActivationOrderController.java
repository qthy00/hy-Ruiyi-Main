package cn.iocoder.yudao.module.activation.controller.admin.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.activation.controller.admin.order.vo.ActivationOrderRespVO;
import cn.iocoder.yudao.module.swap.api.order.SwapOrderApi;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateRespDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderPageDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderPageRespDTO;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderTypeEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/22 20:24
 **/
@Tag(name = "管理后台 - 激活码商户订单")
@RestController
@RequestMapping("/activation/order")
@Validated
public class ActivationOrderController {

    @Resource
    private SwapOrderApi swapOrderApi;


    @PostMapping("/create")
    @Operation(summary = "创建激活码商户订单")
    @PreAuthorize("@ss.hasPermission('activation:order:create')")
    public CommonResult<SwapOrderCreateRespDTO> createDemoOrder(@Valid @RequestBody SwapOrderCreateDTO createReqVO) {
        Long userId = getLoginUserId();
        createReqVO.setUserId(userId);
        createReqVO.setType(SwapOrderTypeEnum.ACTIVATION_DEPOSIT);
        createReqVO.setUserType(UserTypeEnum.ADMIN.getValue());
        SwapOrderCreateRespDTO order = swapOrderApi.createOrder(createReqVO);
        return success(order);
    }

    @GetMapping("/page")
    @Operation(summary = "获得激活码商户订单分页")
    @PreAuthorize("@ss.hasPermission('activation:order:query')")
    public CommonResult<PageResult<ActivationOrderRespVO>> getOrderPage(@Valid SwapOrderPageDTO pageReqVO) {
        Long userId = getLoginUserId();
        List<Integer> types = List.of(SwapOrderTypeEnum.ACTIVATION_DEPOSIT.getType(), SwapOrderTypeEnum.ACTIVATION.getType());
        pageReqVO.setUserId(userId).setTypes(types).setUserType(UserTypeEnum.ADMIN.getValue());
        // 查询订单
        PageResult<SwapOrderPageRespDTO> pageResult = swapOrderApi.getOrderPage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty());
        }
        return success(BeanUtils.toBean(pageResult, ActivationOrderRespVO.class));
    }
}
