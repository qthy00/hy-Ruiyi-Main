package cn.iocoder.yudao.module.statistic.controller.admin.userContentStat;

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

import cn.iocoder.yudao.module.statistic.controller.admin.userContentStat.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.userContentStat.CmsUserContentStatDO;
import cn.iocoder.yudao.module.statistic.service.userContentStat.CmsUserContentStatService;

@Tag(name = "管理后台 - 后台用户内容统计数据")
@RestController
@RequestMapping("/statistic/cms-user-content-stat")
@Validated
public class CmsUserContentStatController {

    @Resource
    private CmsUserContentStatService cmsUserContentStatService;

    @PostMapping("/create")
    @Operation(summary = "创建后台用户内容统计数据")
    @PreAuthorize("@ss.hasPermission('statistic:cms-user-content-stat:create')")
    public CommonResult<Long> createCmsUserContentStat(@Valid @RequestBody CmsUserContentStatSaveReqVO createReqVO) {
        return success(cmsUserContentStatService.createCmsUserContentStat(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新后台用户内容统计数据")
    @PreAuthorize("@ss.hasPermission('statistic:cms-user-content-stat:update')")
    public CommonResult<Boolean> updateCmsUserContentStat(@Valid @RequestBody CmsUserContentStatSaveReqVO updateReqVO) {
        cmsUserContentStatService.updateCmsUserContentStat(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除后台用户内容统计数据")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('statistic:cms-user-content-stat:delete')")
    public CommonResult<Boolean> deleteCmsUserContentStat(@RequestParam("id") Long id) {
        cmsUserContentStatService.deleteCmsUserContentStat(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得后台用户内容统计数据")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('statistic:cms-user-content-stat:query')")
    public CommonResult<CmsUserContentStatRespVO> getCmsUserContentStat(@RequestParam("id") Long id) {
        CmsUserContentStatDO cmsUserContentStat = cmsUserContentStatService.getCmsUserContentStat(id);
        return success(BeanUtils.toBean(cmsUserContentStat, CmsUserContentStatRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得后台用户内容统计数据分页")
    @PreAuthorize("@ss.hasPermission('statistic:cms-user-content-stat:query')")
    public CommonResult<PageResult<CmsUserContentStatRespVO>> getCmsUserContentStatPage(@Valid CmsUserContentStatPageReqVO pageReqVO) {
        PageResult<CmsUserContentStatDO> pageResult = cmsUserContentStatService.getCmsUserContentStatPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsUserContentStatRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出后台用户内容统计数据 Excel")
    @PreAuthorize("@ss.hasPermission('statistic:cms-user-content-stat:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCmsUserContentStatExcel(@Valid CmsUserContentStatPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsUserContentStatDO> list = cmsUserContentStatService.getCmsUserContentStatPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "后台用户内容统计数据.xls", "数据", CmsUserContentStatRespVO.class,
                        BeanUtils.toBean(list, CmsUserContentStatRespVO.class));
    }

}