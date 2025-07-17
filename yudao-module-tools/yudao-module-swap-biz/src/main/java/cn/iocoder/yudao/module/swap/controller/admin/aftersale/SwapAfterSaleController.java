package cn.iocoder.yudao.module.swap.controller.admin.aftersale;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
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

import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.module.swap.service.aftersale.SwapAfterSaleService;

@Tag(name = "管理后台 - 售后订单")
@RestController
@RequestMapping("/swap/after-sale")
@Validated
public class SwapAfterSaleController {

    @Resource
    private SwapAfterSaleService afterSaleService;

    @PostMapping("/create")
    @Operation(summary = "创建售后订单")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:create')")
    public CommonResult<Long> createAfterSale(@Valid @RequestBody SwapAfterSaleSaveReqVO createReqVO) {
        return success(afterSaleService.createAfterSale(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新售后订单")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:update')")
    public CommonResult<Boolean> updateAfterSale(@Valid @RequestBody SwapAfterSaleSaveReqVO updateReqVO) {
        afterSaleService.updateAfterSale(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除售后订单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('swap:after-sale:delete')")
    public CommonResult<Boolean> deleteAfterSale(@RequestParam("id") Long id) {
        afterSaleService.deleteAfterSale(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得售后订单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:query')")
    public CommonResult<SwapAfterSaleRespVO> getAfterSale(@RequestParam("id") Long id) {
        SwapAfterSaleDO afterSale = afterSaleService.getAfterSale(id);
        return success(BeanUtils.toBean(afterSale, SwapAfterSaleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得售后订单分页")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:query')")
    public CommonResult<PageResult<SwapAfterSaleRespVO>> getAfterSalePage(@Valid SwapAfterSalePageReqVO pageReqVO) {
        PageResult<SwapAfterSaleDO> pageResult = afterSaleService.getAfterSalePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SwapAfterSaleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出售后订单 Excel")
    @PreAuthorize("@ss.hasPermission('swap:after-sale:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAfterSaleExcel(@Valid SwapAfterSalePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SwapAfterSaleDO> list = afterSaleService.getAfterSalePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "售后订单.xls", "数据", SwapAfterSaleRespVO.class,
                        BeanUtils.toBean(list, SwapAfterSaleRespVO.class));
    }

}