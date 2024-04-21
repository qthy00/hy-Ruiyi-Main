package cn.iocoder.yudao.module.cms.controller.admin.config;

import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.CmsColumnSimpleRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.convert.db.DBConvert;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataColumnDO;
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

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import cn.iocoder.yudao.module.cms.service.config.CmsDataTableService;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 15:02
 **/
@Tag(name = "CMS - 数据表管理")
@RestController
@RequestMapping("/cms/data-table")
@Validated
public class CmsDataTableController {

    @Resource
    private CmsDataTableService dataTableService;

    @PostMapping("/create")
    @Operation(summary = "创建数据表")
    @PreAuthorize("@ss.hasPermission('cms:data-table:create')")
    public CommonResult<Long> createDataTable(@Valid @RequestBody CmsDataUpdateReqVO createReqVO) {
        return success(dataTableService.createDataTable(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新数据表")
    @PreAuthorize("@ss.hasPermission('cms:data-table:update')")
    public CommonResult<Boolean> updateDataTable(@Valid @RequestBody CmsDataUpdateReqVO updateReqVO) {
        dataTableService.updateDataTable(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除数据表信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:data-table:delete')")
    public CommonResult<Boolean> deleteDataTable(@RequestParam("id") Long id) {
        dataTableService.deleteDataTable(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得表和字段的明细")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:data-table:query')")
    public CommonResult<CmsDataDetailRespVO> getDataTable(@RequestParam("id") Long id) {
        CmsDataTableDO table = dataTableService.getDataTable(id);
        List<CmsDataColumnDO> columns = dataTableService.getCodegenColumnListByTableId(id);
        // 拼装返回
        return success(DBConvert.INSTANCE.convert(table, columns));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得数据表精简信息列表")
    @Parameter(name = "siteId", description = "站点ID", required = true)
    @PreAuthorize("@ss.hasPermission('cms:data-table:query')")
    public CommonResult<List<CmsDataTableSimpleRespVO>> getDataTableSimpleList(@RequestParam("siteId") Long siteId) {
        CmsDataTablePageReqVO reqVO = new CmsDataTablePageReqVO();
        reqVO.setSiteId(siteId);
        List<CmsDataTableDO> list = dataTableService.getDataTableList(reqVO);
        return success(BeanUtils.toBean(list, CmsDataTableSimpleRespVO.class));
    }

    @Operation(summary = "基于数据库的表结构，导入表和字段定义")
    @PostMapping("/create-list")
    @PreAuthorize("@ss.hasPermission('cms:data-table:create')")
    public CommonResult<List<Long>> createDataTableList(@Valid @RequestBody CmsDataCreateListReqVO reqVO) {
        return success(dataTableService.createDataTableList(reqVO));
    }

    @GetMapping("/page")
    @Operation(summary = "获得数据表管理分页")
    @PreAuthorize("@ss.hasPermission('cms:data-table:query')")
    public CommonResult<PageResult<CmsDataTableRespVO>> getDataTablePage(@Valid CmsDataTablePageReqVO pageReqVO) {
        PageResult<CmsDataTableDO> pageResult = dataTableService.getDataTablePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsDataTableRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出数据表管理 Excel")
    @PreAuthorize("@ss.hasPermission('cms:data-table:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDataTableExcel(@Valid CmsDataTablePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsDataTableDO> list = dataTableService.getDataTablePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "数据表管理.xls", "数据", CmsDataTableRespVO.class,
                        BeanUtils.toBean(list, CmsDataTableRespVO.class));
    }

}