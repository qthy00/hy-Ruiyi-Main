package cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper.vo.*;
import cn.iocoder.yudao.module.cms.member.service.qBank.paper.QBankMemberPaperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/9/17 15:43
 **/
@Tag(name = "用户 APP - 用户答卷API")
@RestController
@RequestMapping("/member/paper")
@Validated
public class AppMemberPaperController {


    @Resource
    private QBankMemberPaperService qBankMemberPaperService;

    @PostMapping("/submit")
    @Operation(summary = "提交答题卡")
    public CommonResult<AppPaperSubmitRespVO> submitPaper(@RequestBody AppSubmitPaperReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        AppPaperSubmitRespVO report = qBankMemberPaperService.submitExamPaper(reqVO);
        return success(report);
    }

    @PostMapping("/report")
    @Operation(summary = "生成报告")
    public CommonResult<AppPaperReportRespVO> getReport(@RequestBody AppGenerateReportReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        AppPaperReportRespVO report = qBankMemberPaperService.generatePaperReport(reqVO);
        return success(report);
    }


    @PostMapping("/report-detail")
    @Operation(summary = "生成报告")
    public CommonResult<List<AppPaperReportDetailRespVO>> getReportDetail(@RequestBody AppGenerateReportReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        List<AppPaperReportDetailRespVO> report = qBankMemberPaperService.generatePaperReportDetail(reqVO);
        return success(report);
    }

}
