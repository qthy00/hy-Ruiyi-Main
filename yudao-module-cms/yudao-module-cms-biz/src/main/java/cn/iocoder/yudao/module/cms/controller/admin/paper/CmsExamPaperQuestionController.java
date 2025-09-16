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
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperQuestionDO;
import cn.iocoder.yudao.module.cms.service.paper.CmsExamPaperQuestionService;

@Tag(name = "管理后台 - 试卷题目关联")
@RestController
@RequestMapping("/cms/exam-paper-question")
@Validated
public class CmsExamPaperQuestionController {

    @Resource
    private CmsExamPaperQuestionService examPaperQuestionService;

    @PostMapping("/create")
    @Operation(summary = "创建试卷题目关联")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper-question:create')")
    public CommonResult<Long> createExamPaperQuestion(@Valid @RequestBody CmsExamPaperQuestionSaveReqVO createReqVO) {
        return success(examPaperQuestionService.createExamPaperQuestion(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新试卷题目关联")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper-question:update')")
    public CommonResult<Boolean> updateExamPaperQuestion(@Valid @RequestBody CmsExamPaperQuestionSaveReqVO updateReqVO) {
        examPaperQuestionService.updateExamPaperQuestion(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除试卷题目关联")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:exam-paper-question:delete')")
    public CommonResult<Boolean> deleteExamPaperQuestion(@RequestParam("id") Long id) {
        examPaperQuestionService.deleteExamPaperQuestion(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除试卷题目关联")
                @PreAuthorize("@ss.hasPermission('cms:exam-paper-question:delete')")
    public CommonResult<Boolean> deleteExamPaperQuestionList(@RequestParam("ids") List<Long> ids) {
        examPaperQuestionService.deleteExamPaperQuestionListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得试卷题目关联")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper-question:query')")
    public CommonResult<CmsExamPaperQuestionRespVO> getExamPaperQuestion(@RequestParam("id") Long id) {
        CmsExamPaperQuestionDO examPaperQuestion = examPaperQuestionService.getExamPaperQuestion(id);
        return success(BeanUtils.toBean(examPaperQuestion, CmsExamPaperQuestionRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得试卷题目关联分页")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper-question:query')")
    public CommonResult<PageResult<CmsExamPaperQuestionRespVO>> getExamPaperQuestionPage(@Valid CmsExamPaperQuestionPageReqVO pageReqVO) {
        PageResult<CmsExamPaperQuestionDO> pageResult = examPaperQuestionService.getExamPaperQuestionPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsExamPaperQuestionRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出试卷题目关联 Excel")
    @PreAuthorize("@ss.hasPermission('cms:exam-paper-question:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExamPaperQuestionExcel(@Valid CmsExamPaperQuestionPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsExamPaperQuestionDO> list = examPaperQuestionService.getExamPaperQuestionPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "试卷题目关联.xls", "数据", CmsExamPaperQuestionRespVO.class,
                        BeanUtils.toBean(list, CmsExamPaperQuestionRespVO.class));
    }

}