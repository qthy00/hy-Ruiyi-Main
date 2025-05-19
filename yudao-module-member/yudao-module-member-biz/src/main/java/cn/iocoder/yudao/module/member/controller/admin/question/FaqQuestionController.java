package cn.iocoder.yudao.module.member.controller.admin.question;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import org.checkerframework.checker.units.qual.N;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

import cn.iocoder.yudao.module.member.controller.admin.question.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.question.FaqQuestionDO;
import cn.iocoder.yudao.module.member.service.question.FaqQuestionService;

@Tag(name = "管理后台 - 用户问题反馈")
@RestController
@RequestMapping("/member/faq-question")
@Validated
public class FaqQuestionController {

    @Resource
    private FaqQuestionService faqQuestionService;


    @PutMapping("/update")
    @Operation(summary = "更新用户问题反馈")
    @PreAuthorize("@ss.hasPermission('member:faq-question:update')")
    public CommonResult<Boolean> updateFaqQuestion(@Valid @RequestBody FaqQuestionUpdateReqVO updateReqVO) {
        Long userId = getLoginUserId();

        updateReqVO.setRepliedBy(userId.toString());
        faqQuestionService.updateFaqQuestion(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-public")
    @Operation(summary = "更新用户问题反馈")
    @PreAuthorize("@ss.hasPermission('member:faq-question:update')")
    public CommonResult<Boolean> updateFaqQuestionPublicStatus(@Valid @RequestBody FaqQuestionUpdatePublicReqVO updateReqVO) {

        faqQuestionService.updateFaqQuestionPublicStatus(updateReqVO);
        return success(true);
    }



    @GetMapping("/get")
    @Operation(summary = "获得用户问题反馈")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:faq-question:query')")
    public CommonResult<FaqQuestionRespVO> getFaqQuestion(@RequestParam("id") Long id) {
        FaqQuestionDO faqQuestion = faqQuestionService.getFaqQuestion(id);
        return success(BeanUtils.toBean(faqQuestion, FaqQuestionRespVO.class));
    }




    @GetMapping("/page")
    @Operation(summary = "获得用户问题反馈分页")
    @PreAuthorize("@ss.hasPermission('member:faq-question:query')")
    public CommonResult<PageResult<FaqQuestionRespVO>> getFaqQuestionPage(@Valid FaqQuestionPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<FaqQuestionDO> pageResult = faqQuestionService.getFaqQuestionPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FaqQuestionRespVO.class));
    }


}