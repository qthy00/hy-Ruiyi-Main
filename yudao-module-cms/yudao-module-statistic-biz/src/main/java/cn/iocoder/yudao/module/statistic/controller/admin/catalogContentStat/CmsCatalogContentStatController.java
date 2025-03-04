package cn.iocoder.yudao.module.statistic.controller.admin.catalogContentStat;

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

import cn.iocoder.yudao.module.statistic.controller.admin.catalogContentStat.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.catalogContentStat.CmsCatalogContentStatDO;
import cn.iocoder.yudao.module.statistic.service.catalogContentStat.CmsCatalogContentStatService;

@Tag(name = "管理后台 - 栏目内容统计数据")
@RestController
@RequestMapping("/statistic/cms-catalog-content-stat")
@Validated
public class CmsCatalogContentStatController {

    @Resource
    private CmsCatalogContentStatService cmsCatalogContentStatService;

    @PostMapping("/create")
    @Operation(summary = "创建栏目内容统计数据")
    @PreAuthorize("@ss.hasPermission('statistic:cms-catalog-content-stat:create')")
    public CommonResult<Long> createCmsCatalogContentStat(@Valid @RequestBody CmsCatalogContentStatSaveReqVO createReqVO) {
        return success(cmsCatalogContentStatService.createCmsCatalogContentStat(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新栏目内容统计数据")
    @PreAuthorize("@ss.hasPermission('statistic:cms-catalog-content-stat:update')")
    public CommonResult<Boolean> updateCmsCatalogContentStat(@Valid @RequestBody CmsCatalogContentStatSaveReqVO updateReqVO) {
        cmsCatalogContentStatService.updateCmsCatalogContentStat(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除栏目内容统计数据")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('statistic:cms-catalog-content-stat:delete')")
    public CommonResult<Boolean> deleteCmsCatalogContentStat(@RequestParam("id") Long id) {
        cmsCatalogContentStatService.deleteCmsCatalogContentStat(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得栏目内容统计数据")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('statistic:cms-catalog-content-stat:query')")
    public CommonResult<CmsCatalogContentStatRespVO> getCmsCatalogContentStat(@RequestParam("id") Long id) {
        CmsCatalogContentStatDO cmsCatalogContentStat = cmsCatalogContentStatService.getCmsCatalogContentStat(id);
        return success(BeanUtils.toBean(cmsCatalogContentStat, CmsCatalogContentStatRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得栏目内容统计数据分页")
    @PreAuthorize("@ss.hasPermission('statistic:cms-catalog-content-stat:query')")
    public CommonResult<PageResult<CmsCatalogContentStatRespVO>> getCmsCatalogContentStatPage(@Valid CmsCatalogContentStatPageReqVO pageReqVO) {
        PageResult<CmsCatalogContentStatDO> pageResult = cmsCatalogContentStatService.getCmsCatalogContentStatPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsCatalogContentStatRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出栏目内容统计数据 Excel")
    @PreAuthorize("@ss.hasPermission('statistic:cms-catalog-content-stat:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCmsCatalogContentStatExcel(@Valid CmsCatalogContentStatPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsCatalogContentStatDO> list = cmsCatalogContentStatService.getCmsCatalogContentStatPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "栏目内容统计数据.xls", "数据", CmsCatalogContentStatRespVO.class,
                        BeanUtils.toBean(list, CmsCatalogContentStatRespVO.class));
    }

}