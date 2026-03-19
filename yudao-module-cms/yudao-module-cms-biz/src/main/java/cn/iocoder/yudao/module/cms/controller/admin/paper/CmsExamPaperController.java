package cn.iocoder.yudao.module.cms.controller.admin.paper;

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

import cn.iocoder.yudao.module.cms.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperDO;
import cn.iocoder.yudao.module.cms.service.paper.CmsExamPaperService;

@Tag(name = "管理后台 - 试卷")
@RestController
@RequestMapping("/cms/exam-paper")
@Validated
public class CmsExamPaperController {

    @Resource
    private CmsExamPaperService examPaperService;

    @PostMapping("/create")
    @Operation(summary = "创建试卷")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper:create')")
    public CommonResult<Long> createExamPaper(@Valid @RequestBody CmsExamPaperSaveReqVO createReqVO) {
        return success(examPaperService.createExamPaper(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新试卷")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper:update')")
    public CommonResult<Boolean> updateExamPaper(@Valid @RequestBody CmsExamPaperSaveReqVO updateReqVO) {
        examPaperService.updateExamPaper(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除试卷")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:exam-paper:delete')")
    public CommonResult<Boolean> deleteExamPaper(@RequestParam("id") Long id) {
        examPaperService.deleteExamPaper(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除试卷")
                @PreAuthorize("@ss.hasPermission('cms:exam-paper:delete')")
    public CommonResult<Boolean> deleteExamPaperList(@RequestParam("ids") List<Long> ids) {
        examPaperService.deleteExamPaperListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得试卷")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper:query')")
    public CommonResult<CmsExamPaperRespVO> getExamPaper(@RequestParam("id") Long id) {
        CmsExamPaperDO examPaper = examPaperService.getExamPaper(id);
        return success(BeanUtils.toBean(examPaper, CmsExamPaperRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得试卷分页")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper:query')")
    public CommonResult<PageResult<CmsExamPaperRespVO>> getExamPaperPage(@Valid CmsExamPaperPageReqVO pageReqVO) {
        PageResult<CmsExamPaperDO> pageResult = examPaperService.getExamPaperPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsExamPaperRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出试卷 Excel")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExamPaperExcel(@Valid CmsExamPaperPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsExamPaperDO> list = examPaperService.getExamPaperPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "试卷.xls", "数据", CmsExamPaperRespVO.class,
                        BeanUtils.toBean(list, CmsExamPaperRespVO.class));
    }

}