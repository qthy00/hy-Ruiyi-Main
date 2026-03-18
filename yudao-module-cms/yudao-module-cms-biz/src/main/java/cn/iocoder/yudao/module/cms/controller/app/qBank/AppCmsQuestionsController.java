package cn.iocoder.yudao.module.cms.controller.app.qBank;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.enums.DailyPracticeCountEnum;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-09 23:41
 **/
@Tag(name = "用户 APP - Cms题库")
@RestController
@RequestMapping("/cms/question")
@Validated
@Slf4j
@RequiredArgsConstructor
public class AppCmsQuestionsController {

    private final CmsQuestionService questionService;

    private final CmsSubjectService subjectService;

    @GetMapping("/get")
    @Operation(summary = "获取题目")
    @Parameter(name = "id", description = "题目编号", required = true, example = "1024")
    public CommonResult<AppCmsQuestionRespVO> getQuestion(@RequestParam("id") Long id) {
        CmsQuestionDO question = questionService.getQuestionById(id);
        AppCmsQuestionRespVO respVO = BeanUtils.toBean(question, AppCmsQuestionRespVO.class);
        if(question.getType() == 8) {
            List<CmsQuestionDO> subList = questionService.getQuestionList(question.getContentId());
            respVO.setQuestionList(BeanUtils.toBean(subList, AppQuestionVO.class));
        }
        return success(respVO);
    }


    @PostMapping("/list")
    @Operation(summary = "获取题目列表")
    public CommonResult<PageResult<AppCmsQuestionRespVO>> getQuestionList(@Valid @RequestBody AppCmsQuestionReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUid(userId);
        List<AppCmsQuestionRespVO> list = questionService.getPracticeQuestions(reqVO);
        return success(new PageResult<>(list, (long) list.size()));
    }


    @PostMapping("/wrong-list")
    @Operation(summary = "根据科目id获取错题集的题目列表")
    public CommonResult<PageResult<AppWrongQuestionRespVO>> getWrongQuestionList(@Valid @RequestBody AppCmsQuestionReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUid(userId);
        List<AppWrongQuestionRespVO> list = questionService.getWrongQuestionList(reqVO);
        Long total = questionService.countQuestions(reqVO);
        return success(new PageResult<>(list, total));
    }

    @GetMapping("/day-list")
    @Operation(summary = "根据科目ID生成每日一练的题目列表")
    @Parameter(name = "subjectId", description = "科目ID", required = true, example = "100")
    @Parameter(name = "amount", description = "题目数量（5/10/15/20）", required = true, example = "10")
    @Parameter(name = "date", description = "指定日期（YYYY-MM-DD），不传则取当天", example = "2026-03-18")
    public CommonResult<DailyPracticeRespVO> getDayQuestionList(
            @RequestParam("subjectId") @NotNull(message = "科目ID不能为空") Long subjectId,
            @RequestParam("amount") @NotNull(message = "题目数量不能为空") Integer amount,
            @RequestParam(value = "date", required = false) String date) {
        // 校验数量有效性
        if (!DailyPracticeCountEnum.isValid(amount)) {
            return error(400, "题目数量必须是5、10、15、20之一");
        }
        Long userId = getLoginUserId();
        DailyPracticeRespVO result = questionService.getDailyPracticeQuestions(userId, subjectId, amount, date);
        result.setTotal(amount);
        return success(result);
    }

    @PostMapping("/day-submit")
    @Operation(summary = "提交每日一练")
    @Parameter(name = "date", description = "指定日期（YYYY-MM-DD），不传则取当天", example = "2026-03-18")
    public CommonResult<DailyPracticeSubmitRespVO> submitDailyPractice(
            @Valid @RequestBody DailyPracticeSubmitReqVO reqVO,
            @RequestParam(value = "date", required = false) String date) {
        // 校验数量有效性
        if (!DailyPracticeCountEnum.isValid(reqVO.getAmount())) {
            return error(400, "题目数量必须是5、10、15、20之一");
        }
        Long userId = getLoginUserId();
        DailyPracticeSubmitRespVO result = questionService.submitDailyPractice(userId, reqVO, date);
        return success(result);
    }

    @GetMapping("/day-history")
    @Operation(summary = "获取前6日每日一练历史记录")
    @Parameter(name = "subjectId", description = "科目ID", required = true, example = "100")
    public CommonResult<DailyPracticeHistoryRespVO> getDailyPracticeHistory(
            @RequestParam("subjectId") @NotNull(message = "科目ID不能为空") Long subjectId) {
        Long userId = getLoginUserId();
        DailyPracticeHistoryRespVO result = questionService.getDailyPracticeHistory(userId, subjectId);
        return success(result);
    }

    @GetMapping("/type")
    @Operation(summary = "获取题目类型")
    public CommonResult<List<Integer>> getQuestionType(@Valid @ModelAttribute AppCmsQuestionReqVO reqVO) {
//        List<Integer> list = cmsExamService.getQuestionType(reqVO);
        return success(null);
    }

    @PostMapping("/ai")
    @PermitAll
    @Operation(summary = "获取题目用于AI处理")
    public CommonResult<CmsQuestionAIRespVO> getQuestionForAI(@RequestBody(required = false) CmsQuestionAIReqVO reqVO) {

        CmsQuestionDO question = questionService.getQuestionForAI(reqVO);
        if(question == null) {
            return error(100_401_404,"没有找到题目");
        }
        CmsQuestionAIRespVO.AppQuestionAIVO vo = BeanUtils.toBean(question, CmsQuestionAIRespVO.AppQuestionAIVO.class);
        if(question.getType() == 8) {
            List<CmsQuestionDO> subList = questionService.getQuestionList(question.getContentId());
            subList.sort(Comparator.comparingInt(CmsQuestionDO::getParentSonOrder));
            vo.setSubQuestions(BeanUtils.toBean(subList, BaseQuestionVO.class));
        }
        if(reqVO != null){
            List<CmsClassificationsReqVO> classifications = questionService.getClassificationInfo(question.getContentId());
            vo.setClassifications(classifications);
        }
        CmsQuestionAIRespVO respVO = new CmsQuestionAIRespVO();
        respVO.setQuestionData(vo);
        respVO.setBelong(null);
        return success(respVO);
    }

    @PostMapping("/ai-belong")
    @PermitAll
    @Operation(summary = "获取用于AI处理的归属信息")
    public CommonResult<CmsQuestionAIRespVO> getQuestionBelongForAI(@RequestBody(required = false) CmsQuestionAIReqVO reqVO) {
        CmsQuestionAIRespVO respVO = new CmsQuestionAIRespVO();
        respVO.setBelong(subjectService.getBelong(reqVO));
        return success(respVO);
    }

    @PostMapping("/ai-submit")
    @PermitAll
    @Operation(summary = "保存AI处理后的题目")
    public CommonResult<Boolean> updateQuestionByAI(@Valid @RequestBody CmsQuestionAISaveReqVO reqVO) {
        // 1. 站点ID校验（Controller层仅做请求相关的基础校验）
        Long currentSite = ServletUtils.getCurrentSite();
        if (!IdUtils.validate(currentSite)) {
            return error(100_400_404, "请在请求头中设置参数[Current-Site]的站点ID值");
        }
        questionService.saveQuestionByAI(reqVO, currentSite);
        return success(true);
    }
}
