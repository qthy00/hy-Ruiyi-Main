package cn.iocoder.yudao.module.swap.controller.admin.aftersalelog;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.swap.controller.admin.aftersalelog.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersalelog.SwapAfterSaleLogDO;
import cn.iocoder.yudao.module.swap.service.aftersale.SwapAfterSaleLogService;

@Tag(name = "管理后台 - Swap售后订单日志")
@RestController
@RequestMapping("/swap/after-sale-log")
@Validated
public class SwapAfterSaleLogController {

    @Resource
    private SwapAfterSaleLogService afterSaleLogService;


    @GetMapping("/page")
    @Operation(summary = "获得Swap售后订单日志分页")
    @PreAuthorize("@ss.hasPermission('swap:after-sale-log:query')")
    public CommonResult<PageResult<SwapAfterSaleLogRespVO>> getAfterSaleLogPage(@Valid SwapAfterSaleLogPageReqVO pageReqVO) {
        PageResult<SwapAfterSaleLogDO> pageResult = afterSaleLogService.getAfterSaleLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SwapAfterSaleLogRespVO.class));
    }


}