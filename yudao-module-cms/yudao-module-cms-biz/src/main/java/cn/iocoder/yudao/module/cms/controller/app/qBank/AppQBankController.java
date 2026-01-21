package cn.iocoder.yudao.module.cms.controller.app.qBank;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.TagExamInfoVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppQBankExamReqVO;
import cn.iocoder.yudao.module.cms.service.qBank.CmsQBankService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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

    private final CmsQBankService qBankService;

    @GetMapping("/exam-info")
    @Operation(summary = "获得考试信息")
    @PermitAll
    public CommonResult<List<TagExamInfoVO>> getExamCalendarInfo(@Valid AppQBankExamReqVO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setSiteId(siteId);
        List<TagExamInfoVO> list = qBankService.getExamInfo(reqVO);
        return success(list);
    }
}
