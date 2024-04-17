package cn.iocoder.yudao.module.cms.controller.admin.columnManager;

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

import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.ColumnManagerDO;
import cn.iocoder.yudao.module.cms.service.columnManager.ColumnManagerService;

/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:27
 *
 *  代码说明：
 *      1.控制层
 *      2.
 */


@Tag(name = "管理后台 - 栏目管理")
@RestController
@RequestMapping("/cms/column-manager")
@Validated
public class ColumnManagerController {

    @Resource
    private ColumnManagerService columnManagerService;

    @PostMapping("/create")
    @Operation(summary = "创建栏目管理")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:create')")
    public CommonResult<Long> createColumnManager(@Valid @RequestBody ColumnManagerSaveReqVO createReqVO) {
        return success(columnManagerService.createColumnManager(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新栏目管理")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:update')")
    public CommonResult<Boolean> updateColumnManager(@Valid @RequestBody ColumnManagerSaveReqVO updateReqVO) {
        columnManagerService.updateColumnManager(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除栏目管理")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:column-manager:delete')")
    public CommonResult<Boolean> deleteColumnManager(@RequestParam("id") Long id) {
        columnManagerService.deleteColumnManager(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得栏目管理")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<ColumnManagerRespVO> getColumnManager(@RequestParam("id") Long id) {
        ColumnManagerDO columnManager = columnManagerService.getColumnManager(id);
        return success(BeanUtils.toBean(columnManager, ColumnManagerRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得栏目管理列表")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:query')")
    public CommonResult<List<ColumnManagerRespVO>> getColumnManagerList(@Valid ColumnManagerListReqVO listReqVO) {
        List<ColumnManagerDO> list = columnManagerService.getColumnManagerList(listReqVO);
        return success(BeanUtils.toBean(list, ColumnManagerRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出栏目管理 Excel")
    @PreAuthorize("@ss.hasPermission('cms:column-manager:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportColumnManagerExcel(@Valid ColumnManagerListReqVO listReqVO,
              HttpServletResponse response) throws IOException {
        List<ColumnManagerDO> list = columnManagerService.getColumnManagerList(listReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "栏目管理.xls", "数据", ColumnManagerRespVO.class,
                        BeanUtils.toBean(list, ColumnManagerRespVO.class));
    }

}