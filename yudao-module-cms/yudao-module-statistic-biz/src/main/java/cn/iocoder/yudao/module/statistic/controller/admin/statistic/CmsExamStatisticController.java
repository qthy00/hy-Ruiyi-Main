package cn.iocoder.yudao.module.statistic.controller.admin.statistic;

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

import cn.iocoder.yudao.module.statistic.controller.admin.statistic.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.statistic.CmsExamStatisticDO;
import cn.iocoder.yudao.module.statistic.service.statistic.CmsExamStatisticService;

@Tag(name = "管理后台 - 用户答题统计")
@RestController
@RequestMapping("/statistic/cms-exam-statistic")
@Validated
public class CmsExamStatisticController {

    @Resource
    private CmsExamStatisticService cmsExamStatisticService;

    @PostMapping("/create")
    @Operation(summary = "创建用户答题统计")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-statistic:create')")
    public CommonResult<Long> createCmsExamStatistic(@Valid @RequestBody CmsExamStatisticSaveReqVO createReqVO) {
        return success(cmsExamStatisticService.createCmsExamStatistic(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户答题统计")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-statistic:update')")
    public CommonResult<Boolean> updateCmsExamStatistic(@Valid @RequestBody CmsExamStatisticSaveReqVO updateReqVO) {
        cmsExamStatisticService.updateCmsExamStatistic(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户答题统计")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-statistic:delete')")
    public CommonResult<Boolean> deleteCmsExamStatistic(@RequestParam("id") Long id) {
        cmsExamStatisticService.deleteCmsExamStatistic(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户答题统计")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-statistic:query')")
    public CommonResult<CmsExamStatisticRespVO> getCmsExamStatistic(@RequestParam("id") Long id) {
        CmsExamStatisticDO cmsExamStatistic = cmsExamStatisticService.getCmsExamStatistic(id);
        return success(BeanUtils.toBean(cmsExamStatistic, CmsExamStatisticRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户答题统计分页")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-statistic:query')")
    public CommonResult<PageResult<CmsExamStatisticRespVO>> getCmsExamStatisticPage(@Valid CmsExamStatisticPageReqVO pageReqVO) {
        PageResult<CmsExamStatisticDO> pageResult = cmsExamStatisticService.getCmsExamStatisticPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsExamStatisticRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户答题统计 Excel")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-statistic:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCmsExamStatisticExcel(@Valid CmsExamStatisticPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsExamStatisticDO> list = cmsExamStatisticService.getCmsExamStatisticPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户答题统计.xls", "数据", CmsExamStatisticRespVO.class,
                        BeanUtils.toBean(list, CmsExamStatisticRespVO.class));
    }

}