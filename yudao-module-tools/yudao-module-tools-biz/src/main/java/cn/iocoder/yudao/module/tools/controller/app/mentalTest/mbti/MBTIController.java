package cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.swap.api.order.SwapOrderApi;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.MbtiResult;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.QuestionnaireRespVO;
import cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo.SubmitQuestionnaireVO;
import cn.iocoder.yudao.module.tools.service.mentalTest.mbti.CmsMbtiService;
import cn.iocoder.yudao.module.tools.service.testSession.TestSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/10 06:04
 **/
@Tag(name = "用户 APP - MBTI测试接口")
@RestController
@RequestMapping("/cms/mbti")
@Validated
@RequiredArgsConstructor
public class MBTIController {


    private final CmsMbtiService mbtiService;

    private final SwapOrderApi swapOrderApi;

    private final TestSessionService testService;


    @GetMapping("/get")
    @Operation(summary = "获取测试题")
    @Parameter(name = "type", description = "测试类型", required = true, example = "1024")
    public CommonResult<QuestionnaireRespVO> getQuestionnaire(@RequestParam("type") String type) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        return success(mbtiService.getQuestionnaire(userId, siteId, type));
    }


    // 提交答案
    @PostMapping("/submit")
    @Operation(summary = "提交答案")
    public CommonResult<Boolean> submitAnswers(@Valid @RequestBody SubmitQuestionnaireVO reqVO) throws IOException {
        Long userId = getLoginUserId();
        if (!IdUtils.validate(userId)) {
            return error(401, "用户未登录");
        }
        testService.evaluate(reqVO, userId);

        //SwapOrderCreateRespDTO order = swapOrderApi.createOrder(new SwapOrderCreateDTO()
        //        .setUserId(userId)
        //        .setItemId(reqVO.getToolId())
        //        .setPointStatus(false));
        //
        //SubmitRespVO respVO = new SubmitRespVO()
        //        .setOrderId(order.getId())
        //        .setPayOrderId(order.getPayOrderId())
        //        .setSessionId(reqVO.getSessionId());

        return success(true);
    }


    @GetMapping("/result")
    @Operation(summary = "获取测试题答案")
    @Parameter(name = "id", description = "测试ID", required = true, example = "1024")
    public CommonResult<MbtiResult> getQuestionnaire(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        return success(testService.getSessionResult(userId, id));
    }

    //@GetMapping("/test")
    //@Operation(summary = "测试")
    //@PermitAll
    //public CommonResult<Boolean> getQuestionnaireList() {
    //    mbtiService.addQuestion();
    //    return success(true);
    //}
}
