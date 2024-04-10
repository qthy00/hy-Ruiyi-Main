package cn.iocoder.yudao.module.cms.controller.admin.columnSetup;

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

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.columnSetup.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnSetup.ColumnSetupDO;
import cn.iocoder.yudao.module.cms.service.columnSetup.ColumnSetupService;

@Tag(name = "管理后台 - 栏目设置 ")
@RestController
@RequestMapping("/cms/column-setup")
@Validated
public class ColumnSetupController {

    @Resource
    private ColumnSetupService columnSetupService;

    @PostMapping("/create")
    @Operation(summary = "创建栏目设置 ")
    @PreAuthorize("@ss.hasPermission('cms:column-setup:create')")
    public CommonResult<Integer> createColumnSetup(@Valid @RequestBody ColumnSetupSaveReqVO createReqVO) {
        return success(columnSetupService.createColumnSetup(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新栏目设置 ")
    @PreAuthorize("@ss.hasPermission('cms:column-setup:update')")
    public CommonResult<Boolean> updateColumnSetup(@Valid @RequestBody ColumnSetupSaveReqVO updateReqVO) {
        columnSetupService.updateColumnSetup(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除栏目设置 ")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:column-setup:delete')")
    public CommonResult<Boolean> deleteColumnSetup(@RequestParam("id") Integer id) {
        columnSetupService.deleteColumnSetup(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得栏目设置 ")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-setup:query')")
    public CommonResult<ColumnSetupRespVO> getColumnSetup(@RequestParam("id") Integer id) {
        ColumnSetupDO columnSetup = columnSetupService.getColumnSetup(id);
        return success(BeanUtils.toBean(columnSetup, ColumnSetupRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得栏目设置 分页")
    @PreAuthorize("@ss.hasPermission('cms:column-setup:query')")
    public CommonResult<PageResult<ColumnSetupRespVO>> getColumnSetupPage(@Valid ColumnSetupPageReqVO pageReqVO) {
        PageResult<ColumnSetupDO> pageResult = columnSetupService.getColumnSetupPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ColumnSetupRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出栏目设置  Excel")
    @PreAuthorize("@ss.hasPermission('cms:column-setup:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportColumnSetupExcel(@Valid ColumnSetupPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ColumnSetupDO> list = columnSetupService.getColumnSetupPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "栏目设置 .xls", "数据", ColumnSetupRespVO.class,
                        BeanUtils.toBean(list, ColumnSetupRespVO.class));
    }

}