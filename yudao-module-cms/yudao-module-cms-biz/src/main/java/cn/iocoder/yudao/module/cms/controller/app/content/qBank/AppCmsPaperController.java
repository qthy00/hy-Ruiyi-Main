package cn.iocoder.yudao.module.cms.controller.app.content.qBank;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.AppExamPaperRespVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.AppGenerateExamReqVO;
import cn.iocoder.yudao.module.cms.service.content.exam.CmsExamService;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.MemberToolAccessRespVO;
import cn.iocoder.yudao.module.member.service.tool.MemberToolAccessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description  Cms题库试卷控制器
 * @date 2024-06-16 15:29
 **/

@Tag(name = "用户 APP - Cms试卷API")
@RestController
@RequestMapping("/cms/paper")
@Validated
public class AppCmsPaperController {

    @Resource
    private CmsExamService examService;

    @Resource
    private MemberToolAccessService toolAccessService;

    @PostMapping("/generate")
    @Operation(summary = "生成试卷")
    public CommonResult<AppExamPaperRespVO> getCmsSubjectListByColumnId(@RequestBody AppGenerateExamReqVO reqVO) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setUserId(userId);
        MemberToolAccessRespVO toolAccess = toolAccessService.updateToolAccessDecrement(reqVO.getToolId(), userId, siteId);
        if(toolAccess != null && "trial".equals(toolAccess.getType())) {
            return error(1_030_001_404, "请购买后使用完整功能");
        }

        AppExamPaperRespVO paper = examService.generateExamPaper(reqVO);
        return success(paper);
    }


}
