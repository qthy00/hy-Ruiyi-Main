package cn.iocoder.yudao.module.cms.controller.app.exam;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.controller.app.exam.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.exam.vo.AppCmsQuestionRespVO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    private final CmsContentService contentService;

    private final CmsQuestionService questionService;

    @PostMapping("/list")
    @Operation(summary = "获取题目列表")
    public CommonResult<PageResult<AppCmsQuestionRespVO>> getChapterList(@Valid @RequestBody AppCmsQuestionReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUid(userId);
        List<AppCmsQuestionRespVO> list = questionService.getPracticeQuestions(reqVO);
        return success(new PageResult<>(list, (long) list.size()));
    }


    @GetMapping("/wrong-list")
    @Operation(summary = "根据科目id获取错题集的题目列表")

    public CommonResult<List<AppCmsQuestionRespVO>> getWrongQuestionList(@Valid @ModelAttribute AppCmsQuestionReqVO reqVO) {
        log.info("getChapterList reqVO:{}",reqVO);
//        List<AppCmsQuestionRespVO> list = cmsExamService.getWrongQuestionList(reqVO);
        return success(null);
    }

    @GetMapping("/day-list")
    @Operation(summary = "根据科目ID每日一练的题目列表")

    public CommonResult<List<AppCmsQuestionRespVO>> getDayQuestionList(@Valid @ModelAttribute AppCmsQuestionReqVO reqVO) {
        log.info("getChapterList reqVO:{}",reqVO);
//        List<AppCmsQuestionRespVO> list = cmsExamService.getDayQuestionList(reqVO);
        return success(null);
    }

    @GetMapping("/type")
    @Operation(summary = "获取题目类型")
    public CommonResult<List<Integer>> getQuestionType(@Valid @ModelAttribute AppCmsQuestionReqVO reqVO) {
//        List<Integer> list = cmsExamService.getQuestionType(reqVO);
        return success(null);
    }
}
