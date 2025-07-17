package cn.iocoder.yudao.module.swap.controller.admin.aftersalelog;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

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

    @PostMapping("/create")
    @Operation(summary = "创建Swap售后订单日志")
    @PreAuthorize("@ss.hasPermission('swap:after-sale-log:create')")
    public CommonResult<Long> createAfterSaleLog(@Valid @RequestBody SwapAfterSaleLogSaveReqVO createReqVO) {
        return success(afterSaleLogService.createAfterSaleLog(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新Swap售后订单日志")
    @PreAuthorize("@ss.hasPermission('swap:after-sale-log:update')")
    public CommonResult<Boolean> updateAfterSaleLog(@Valid @RequestBody SwapAfterSaleLogSaveReqVO updateReqVO) {
        afterSaleLogService.updateAfterSaleLog(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除Swap售后订单日志")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('swap:after-sale-log:delete')")
    public CommonResult<Boolean> deleteAfterSaleLog(@RequestParam("id") Long id) {
        afterSaleLogService.deleteAfterSaleLog(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得Swap售后订单日志")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('swap:after-sale-log:query')")
    public CommonResult<SwapAfterSaleLogRespVO> getAfterSaleLog(@RequestParam("id") Long id) {
        SwapAfterSaleLogDO afterSaleLog = afterSaleLogService.getAfterSaleLog(id);
        return success(BeanUtils.toBean(afterSaleLog, SwapAfterSaleLogRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得Swap售后订单日志分页")
    @PreAuthorize("@ss.hasPermission('swap:after-sale-log:query')")
    public CommonResult<PageResult<SwapAfterSaleLogRespVO>> getAfterSaleLogPage(@Valid SwapAfterSaleLogPageReqVO pageReqVO) {
        PageResult<SwapAfterSaleLogDO> pageResult = afterSaleLogService.getAfterSaleLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SwapAfterSaleLogRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出Swap售后订单日志 Excel")
    @PreAuthorize("@ss.hasPermission('swap:after-sale-log:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAfterSaleLogExcel(@Valid SwapAfterSaleLogPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SwapAfterSaleLogDO> list = afterSaleLogService.getAfterSaleLogPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "Swap售后订单日志.xls", "数据", SwapAfterSaleLogRespVO.class,
                        BeanUtils.toBean(list, SwapAfterSaleLogRespVO.class));
    }

}