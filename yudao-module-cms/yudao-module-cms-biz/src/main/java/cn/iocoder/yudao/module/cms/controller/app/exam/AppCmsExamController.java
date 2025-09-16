package cn.iocoder.yudao.module.cms.controller.app.exam;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.app.exam.vo.*;
import cn.iocoder.yudao.module.cms.service.content.exam.CmsExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description  Cms标签控制器
 * @date 2024-06-16 15:29
 **/

@Tag(name = "用户 APP - Cms试卷API")
@RestController
@RequestMapping("/cms/exam")
@Validated
public class AppCmsExamController {

    @Resource
    private CmsExamService examService;

    @PostMapping("/generate")
    @Operation(summary = "生成试卷")
    public CommonResult<AppExamPaperRespVO> getCmsSubjectListByColumnId(@RequestBody AppGenerateExamReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        AppExamPaperRespVO paper = examService.generateExamPaper(reqVO);
        return success(paper);
    }


    @PostMapping("/submit")
    @Operation(summary = "提交答题卡")
    public CommonResult<AppPaperSubmitRespVO> submitPaper(@RequestBody AppSubmitPaperReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        AppPaperSubmitRespVO report = examService.submitExamPaper(reqVO);
        return success(report);
    }


    @PostMapping("/report")
    @Operation(summary = "生成报告")
    public CommonResult<AppPaperReportRespVO> getReport(@RequestBody AppGenerateReportReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        AppPaperReportRespVO report = examService.generatePaperReport(reqVO);
        return success(report);
    }


}
