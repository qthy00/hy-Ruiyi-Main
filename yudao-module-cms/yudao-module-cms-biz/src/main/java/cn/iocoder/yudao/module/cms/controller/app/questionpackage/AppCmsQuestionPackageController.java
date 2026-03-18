package cn.iocoder.yudao.module.cms.controller.app.questionpackage;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.app.questionpackage.vo.AppCmsQuestionPackageRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.questionpackage.CmsQuestionPackageDO;
import cn.iocoder.yudao.module.cms.service.questionpackage.CmsQuestionPackageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "客户端 - 题库套餐")
@RestController
@RequestMapping("/cms/question-package")
@RequiredArgsConstructor
@Validated
public class AppCmsQuestionPackageController {

    private final CmsQuestionPackageService questionPackageService;

    @GetMapping("/list")
    @Operation(summary = "根据栏目获取题库套餐列表")
    @Parameter(name = "columnId", description = "栏目ID（证书分类）", required = true)
    @PermitAll
    public CommonResult<List<AppCmsQuestionPackageRespVO>> getQuestionPackageListByColumnId(@RequestParam("columnId") Long columnId) {
        List<CmsQuestionPackageDO> list = questionPackageService.getQuestionPackageListByColumnId(columnId);
        // 只返回客户端需要的字段
        List<AppCmsQuestionPackageRespVO> result = list.stream()
                .map(pkg -> {
                    AppCmsQuestionPackageRespVO vo = new AppCmsQuestionPackageRespVO();
                    vo.setId(pkg.getId());
                    vo.setName(pkg.getName());
                    vo.setColumnId(pkg.getColumnId());
                    vo.setPrice(pkg.getPrice());
                    vo.setOriginalPrice(pkg.getOriginalPrice());
                    vo.setValidDays(pkg.getValidDays());
                    vo.setQuestionLimit(pkg.getQuestionLimit());
                    vo.setPracticeLimit(pkg.getPracticeLimit());
                    vo.setDescription(pkg.getDescription());
                    vo.setIcon(pkg.getIcon());
                    return vo;
                })
                .toList();
        return success(result);
    }

    @GetMapping("/get")
    @Operation(summary = "获取题库套餐详情")
    @Parameter(name = "id", description = "套餐ID", required = true)
    public CommonResult<AppCmsQuestionPackageRespVO> getQuestionPackage(@RequestParam("id") Long id) {
        CmsQuestionPackageDO pkg = questionPackageService.getQuestionPackage(id);
        if (pkg == null) {
            return success(null);
        }
        AppCmsQuestionPackageRespVO vo = new AppCmsQuestionPackageRespVO();
        vo.setId(pkg.getId());
        vo.setName(pkg.getName());
        vo.setColumnId(pkg.getColumnId());
        vo.setPrice(pkg.getPrice());
        vo.setOriginalPrice(pkg.getOriginalPrice());
        vo.setValidDays(pkg.getValidDays());
        vo.setQuestionLimit(pkg.getQuestionLimit());
        vo.setPracticeLimit(pkg.getPracticeLimit());
        vo.setDescription(pkg.getDescription());
        vo.setIcon(pkg.getIcon());
        return success(vo);
    }

}