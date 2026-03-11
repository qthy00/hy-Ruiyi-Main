package cn.iocoder.yudao.module.cms.controller.app.qBank;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.TagExamInfoVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsCatalogListReqVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsColumnTreeRespVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppExamDetailRespVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppQBankExamReqVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppSimpleQuestionRespVO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.qBank.CmsQBankService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2026/1/20 22:40
 **/
@Tag(name = "用户APP - 题库相关接口")
@RestController
@RequestMapping("/cms/qBank")
@Validated
@RequiredArgsConstructor
public class AppQBankController {

    private final CmsColumnService cmsColumnService;

    private final CmsQBankService qBankService;

    private final CmsQuestionService questionService;

    @GetMapping("/exam-detail")
    @Operation(summary = "获取首页考试详情数据")
    @Parameter(name = "catalogId", description = "栏目ID")
    @PermitAll
    public CommonResult<AppExamDetailRespVO> getHomeExamInfo(@RequestParam(value = "catalogId") Long catalogId) {
        Long siteId = ServletUtils.getCurrentSite();
        AppExamDetailRespVO result = qBankService.getExamDetail(catalogId, siteId);
        return success(result);
    }

    @GetMapping("/exam-info")
    @Operation(summary = "获得考试信息")
    @PermitAll
    public CommonResult<List<TagExamInfoVO>> getExamCalendarInfo(@Valid AppQBankExamReqVO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setSiteId(siteId);
        List<TagExamInfoVO> list = qBankService.getExamInfo(reqVO);
        return success(list);
    }

    @GetMapping("/simple-questions")
    @Operation(summary = "获得题目信息")
    @PermitAll
    @Parameter(name = "type", required = false, description = "属性：1-最新", example = "1")
    @Parameter(name = "limit", required = false, description = "数量", example = "20")
    public CommonResult<List<AppSimpleQuestionRespVO>> getSimpleQuestionsInfo(@RequestParam(required = false) Integer type,
                                                                              @RequestParam(required = false) Integer limit) {
        Long siteId = ServletUtils.getCurrentSite();

        List<AppSimpleQuestionRespVO> list = questionService.getSimpleQuestionsInfo(type, limit, siteId);
        return success(list);
    }
}
