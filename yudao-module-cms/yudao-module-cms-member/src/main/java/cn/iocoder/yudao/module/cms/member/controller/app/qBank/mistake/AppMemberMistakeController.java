package cn.iocoder.yudao.module.cms.member.controller.app.qBank.mistake;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.mistake.vo.AppMistakeStatsRespVO;
import cn.iocoder.yudao.module.cms.member.service.qBank.mistakes.QBankMemberMistakesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-13 22:28
 **/
@Tag(name = "用户 APP - Cms题目错题集")
@RestController
@RequestMapping("/member/mistakes")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AppMemberMistakeController {

    @Resource
    private QBankMemberMistakesService qBankMistakeService;

    @GetMapping("/stats")
    @Operation(summary = "批量统计")
    @Parameter(name = "categoryId", description = "栏目编号", required = false, example = "1024")
    public CommonResult<AppMistakeStatsRespVO> getMistakeStats(@RequestParam(value = "categoryId", required = false) Long categoryId) {
        AppMistakeStatsRespVO mistakeStats = qBankMistakeService.getMistakeStats(getLoginUserId(), categoryId);
        return success(mistakeStats);
    }


}
