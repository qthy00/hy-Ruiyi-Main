package cn.iocoder.yudao.module.activation.controller.admin.log;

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

import cn.iocoder.yudao.module.activation.controller.admin.log.vo.*;
import cn.iocoder.yudao.module.activation.dal.dataobject.log.ActivationLogDO;
import cn.iocoder.yudao.module.activation.service.log.ActivationLogService;

@Tag(name = "管理后台 - 激活码操作日志")
@RestController
@RequestMapping("/activation/log")
@Validated
public class ActivationLogController {

    @Resource
    private ActivationLogService logService;

    @PostMapping("/create")
    @Operation(summary = "创建激活码操作日志")
    @PreAuthorize("@ss.hasPermission('activation:log:create')")
    public CommonResult<Long> createLog(@Valid @RequestBody ActivationLogSaveReqVO createReqVO) {
        return success(logService.createLog(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新激活码操作日志")
    @PreAuthorize("@ss.hasPermission('activation:log:update')")
    public CommonResult<Boolean> updateLog(@Valid @RequestBody ActivationLogSaveReqVO updateReqVO) {
        logService.updateLog(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除激活码操作日志")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('activation:log:delete')")
    public CommonResult<Boolean> deleteLog(@RequestParam("id") Long id) {
        logService.deleteLog(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除激活码操作日志")
                @PreAuthorize("@ss.hasPermission('activation:log:delete')")
    public CommonResult<Boolean> deleteLogList(@RequestParam("ids") List<Long> ids) {
        logService.deleteLogListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得激活码操作日志")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('activation:log:query')")
    public CommonResult<ActivationLogRespVO> getLog(@RequestParam("id") Long id) {
        ActivationLogDO log = logService.getLog(id);
        return success(BeanUtils.toBean(log, ActivationLogRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得激活码操作日志分页")
    @PreAuthorize("@ss.hasPermission('activation:log:query')")
    public CommonResult<PageResult<ActivationLogRespVO>> getLogPage(@Valid ActivationLogPageReqVO pageReqVO) {
        PageResult<ActivationLogDO> pageResult = logService.getLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ActivationLogRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出激活码操作日志 Excel")
    @PreAuthorize("@ss.hasPermission('activation:log:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportLogExcel(@Valid ActivationLogPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ActivationLogDO> list = logService.getLogPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "激活码操作日志.xls", "数据", ActivationLogRespVO.class,
                        BeanUtils.toBean(list, ActivationLogRespVO.class));
    }

}