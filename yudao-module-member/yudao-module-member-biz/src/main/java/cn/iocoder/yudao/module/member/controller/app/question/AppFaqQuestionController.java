package cn.iocoder.yudao.module.member.controller.app.question;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.controller.admin.question.vo.FaqQuestionPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.question.vo.FaqQuestionRespVO;
import cn.iocoder.yudao.module.member.controller.app.question.vo.FaqQuestionSaveReqVO;
import cn.iocoder.yudao.module.member.controller.app.question.vo.FaqReportSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.question.FaqQuestionDO;
import cn.iocoder.yudao.module.member.service.question.FaqQuestionService;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "APP - 用户问题反馈")
@RestController
@RequestMapping("/member/faq-question")
@Validated
public class AppFaqQuestionController {

    @Resource
    private FaqQuestionService faqQuestionService;

    @Resource
    private DictDataApi dictDataApi;

    @PostMapping("/create")
    @Operation(summary = "创建用户问题反馈")
    public CommonResult<Long> createFaqQuestion(@Valid @RequestBody FaqQuestionSaveReqVO createReqVO) {
        Long userId = getLoginUserId();
        createReqVO.setUserId(userId);
        Long siteId  = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(faqQuestionService.createFaqQuestion(createReqVO));
    }

    @PostMapping("/report")
    @Operation(summary = "用户举报反馈")
    public CommonResult<Long> reportFaqQuestion(@Valid @RequestBody FaqReportSaveReqVO reqVO) {
        Long userId = getLoginUserId();
        if(userId == null) {
            return error(404, "请先登录");
        }
        FaqQuestionSaveReqVO createReqVO = BeanUtils.toBean(reqVO, FaqQuestionSaveReqVO.class);
        createReqVO.setUserId(userId);
        Long siteId  = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        createReqVO.setCategory(2);
        return success(faqQuestionService.createFaqQuestion(createReqVO));
    }


    @GetMapping("/page")
    @Operation(summary = "获得用户问题反馈分页")
    public CommonResult<PageResult<FaqQuestionRespVO>> getFaqQuestionPage(@Valid FaqQuestionPageReqVO pageReqVO) {
        Long userId = getLoginUserId();
        pageReqVO.setUserId(userId);
        PageResult<FaqQuestionDO> pageResult = faqQuestionService.getFaqQuestionPage(pageReqVO);
        PageResult<FaqQuestionRespVO> resp = BeanUtils.toBean(pageResult, FaqQuestionRespVO.class);

        Map<String, String> categoryDictMap = dictDataApi.getDictDataMap("cms_faq_type");
        Map<String, String> statusDictMap = dictDataApi.getDictDataMap("cms_faq_question_status");


        resp.getList().forEach(item -> {
            item.setCategoryName(categoryDictMap.getOrDefault(item.getCategory().toString(), "未知分类"));
            item.setStatusName(statusDictMap.getOrDefault(item.getStatus().toString(), "未知状态"));
        });

        return success(resp);
    }



}