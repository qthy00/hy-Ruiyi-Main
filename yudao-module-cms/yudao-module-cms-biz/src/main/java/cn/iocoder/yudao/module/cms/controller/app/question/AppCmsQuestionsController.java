package cn.iocoder.yudao.module.cms.controller.app.question;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterRespVO;
import cn.iocoder.yudao.module.cms.controller.app.question.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.question.vo.AppCmsQuestionRespVO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-09 23:41
 **/
@Tag(name = "用户 APP - Cms题目")
@RestController
@RequestMapping("/cms/question")
@Validated
@Slf4j
public class AppCmsQuestionsController {

    @Resource
    private CmsContentService cmsContentService;
    @GetMapping("/list")
    @Operation(summary = "根据科目id获取题目列表")
    public CommonResult<List<AppCmsQuestionRespVO>> getChapterList(@Valid AppCmsQuestionReqVO reqVO) {
        log.info("getChapterList reqVO:{}",reqVO);
        List<AppCmsQuestionRespVO> list = cmsContentService.getPracticeQuestions(reqVO);
        return success(list);
    }
}
