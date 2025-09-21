package cn.iocoder.yudao.module.cms.controller.app.qBank;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppCmsQuestionRespVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppQuestionVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppWrongQuestionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
