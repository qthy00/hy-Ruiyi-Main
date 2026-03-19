package cn.iocoder.yudao.module.cms.controller.app.faq;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.faq.vo.CmsFaqRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.faq.CmsFaqDO;
import cn.iocoder.yudao.module.cms.service.faq.CmsFaqService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 APP - 常见问题")
@RestController
@RequestMapping("/cms/faq")
@Validated
public class AppCmsFaqController {

    @Resource
    private CmsFaqService faqService;



    @GetMapping("/get")
    @Operation(summary = "获得常见问题")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<CmsFaqRespVO> getFaq(@RequestParam("id") Long id) {
        CmsFaqDO faq = faqService.getFaq(id);
        return success(BeanUtils.toBean(faq, CmsFaqRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得常见问题分页")
    public CommonResult<List<CmsFaqRespVO>> getFaqCommonList() {
        List<CmsFaqDO> list = faqService.getFaqCommonList();
        return success(BeanUtils.toBean(list, CmsFaqRespVO.class));
    }


}