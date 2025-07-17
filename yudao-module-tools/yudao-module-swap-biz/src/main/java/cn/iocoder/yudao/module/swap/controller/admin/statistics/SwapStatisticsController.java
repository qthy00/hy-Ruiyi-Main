package cn.iocoder.yudao.module.swap.controller.admin.statistics;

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

import cn.iocoder.yudao.module.swap.controller.admin.statistics.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.statistics.SwapStatisticsDO;
import cn.iocoder.yudao.module.swap.service.statistics.SwapStatisticsService;

@Tag(name = "管理后台 - Swap交易统计")
@RestController
@RequestMapping("/swap/statistics")
@Validated
public class SwapStatisticsController {

    @Resource
    private SwapStatisticsService statisticsService;

    @PostMapping("/create")
    @Operation(summary = "创建Swap交易统计")
    @PreAuthorize("@ss.hasPermission('swap:statistics:create')")
    public CommonResult<Long> createStatistics(@Valid @RequestBody SwapStatisticsSaveReqVO createReqVO) {
        return success(statisticsService.createStatistics(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新Swap交易统计")
    @PreAuthorize("@ss.hasPermission('swap:statistics:update')")
    public CommonResult<Boolean> updateStatistics(@Valid @RequestBody SwapStatisticsSaveReqVO updateReqVO) {
        statisticsService.updateStatistics(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除Swap交易统计")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('swap:statistics:delete')")
    public CommonResult<Boolean> deleteStatistics(@RequestParam("id") Long id) {
        statisticsService.deleteStatistics(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得Swap交易统计")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('swap:statistics:query')")
    public CommonResult<SwapStatisticsRespVO> getStatistics(@RequestParam("id") Long id) {
        SwapStatisticsDO statistics = statisticsService.getStatistics(id);
        return success(BeanUtils.toBean(statistics, SwapStatisticsRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得Swap交易统计分页")
    @PreAuthorize("@ss.hasPermission('swap:statistics:query')")
    public CommonResult<PageResult<SwapStatisticsRespVO>> getStatisticsPage(@Valid SwapStatisticsPageReqVO pageReqVO) {
        PageResult<SwapStatisticsDO> pageResult = statisticsService.getStatisticsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SwapStatisticsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出Swap交易统计 Excel")
    @PreAuthorize("@ss.hasPermission('swap:statistics:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportStatisticsExcel(@Valid SwapStatisticsPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SwapStatisticsDO> list = statisticsService.getStatisticsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "Swap交易统计.xls", "数据", SwapStatisticsRespVO.class,
                        BeanUtils.toBean(list, SwapStatisticsRespVO.class));
    }

}