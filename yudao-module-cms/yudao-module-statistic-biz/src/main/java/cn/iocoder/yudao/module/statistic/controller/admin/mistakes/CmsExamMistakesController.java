package cn.iocoder.yudao.module.statistic.controller.admin.mistakes;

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

import cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.mistakes.CmsExamMistakesDO;
import cn.iocoder.yudao.module.statistic.service.mistakes.CmsExamMistakesService;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-16 1:02
 **/
@Tag(name = "管理后台 - 用户错题记录")
@RestController
@RequestMapping("/statistic/cms-exam-mistakes")
@Validated
public class CmsExamMistakesController {

    @Resource
    private CmsExamMistakesService cmsExamMistakesService;

    @PostMapping("/create")
    @Operation(summary = "创建用户错题记录")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-mistakes:create')")
    public CommonResult<Long> createCmsExamMistakes(@Valid @RequestBody CmsExamMistakesSaveReqVO createReqVO) {
        return success(cmsExamMistakesService.createCmsExamMistakes(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户错题记录")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-mistakes:update')")
    public CommonResult<Boolean> updateCmsExamMistakes(@Valid @RequestBody CmsExamMistakesSaveReqVO updateReqVO) {
        cmsExamMistakesService.updateCmsExamMistakes(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户错题记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-mistakes:delete')")
    public CommonResult<Boolean> deleteCmsExamMistakes(@RequestParam("id") Long id) {
        cmsExamMistakesService.deleteCmsExamMistakes(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户错题记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-mistakes:query')")
    public CommonResult<CmsExamMistakesRespVO> getCmsExamMistakes(@RequestParam("id") Long id) {
        CmsExamMistakesDO cmsExamMistakes = cmsExamMistakesService.getCmsExamMistakes(id);
        return success(BeanUtils.toBean(cmsExamMistakes, CmsExamMistakesRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户错题记录分页")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-mistakes:query')")
    public CommonResult<PageResult<CmsExamMistakesRespVO>> getCmsExamMistakesPage(@Valid CmsExamMistakesPageReqVO pageReqVO) {
        PageResult<CmsExamMistakesDO> pageResult = cmsExamMistakesService.getCmsExamMistakesPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsExamMistakesRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户错题记录 Excel")
    @PreAuthorize("@ss.hasPermission('statistic:cms-exam-mistakes:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCmsExamMistakesExcel(@Valid CmsExamMistakesPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsExamMistakesDO> list = cmsExamMistakesService.getCmsExamMistakesPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户错题记录.xls", "数据", CmsExamMistakesRespVO.class,
                        BeanUtils.toBean(list, CmsExamMistakesRespVO.class));
    }

}