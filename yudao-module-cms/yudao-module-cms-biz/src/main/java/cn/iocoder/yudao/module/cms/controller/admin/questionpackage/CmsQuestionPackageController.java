package cn.iocoder.yudao.module.cms.controller.admin.questionpackage;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.questionpackage.CmsQuestionPackageDO;
import cn.iocoder.yudao.module.cms.service.questionpackage.CmsQuestionPackageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 题库套餐")
@RestController
@RequestMapping("/cms/question-package")
@RequiredArgsConstructor
public class CmsQuestionPackageController {

    private final CmsQuestionPackageService questionPackageService;

    @PostMapping("/create")
    @Operation(summary = "创建题库套餐")
    @PreAuthorize("@ss.hasPermission('cms:question-package:create')")
    public CommonResult<Long> createQuestionPackage(@Validated @RequestBody CmsQuestionPackageSaveReqVO createReqVO) {
        return success(questionPackageService.createQuestionPackage(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新题库套餐")
    @PreAuthorize("@ss.hasPermission('cms:question-package:update')")
    public CommonResult<Boolean> updateQuestionPackage(@Validated @RequestBody CmsQuestionPackageSaveReqVO updateReqVO) {
        questionPackageService.updateQuestionPackage(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除题库套餐")
    @Parameter(name = "id", description = "套餐ID", required = true)
    @PreAuthorize("@ss.hasPermission('cms:question-package:delete')")
    public CommonResult<Boolean> deleteQuestionPackage(@RequestParam("id") Long id) {
        questionPackageService.deleteQuestionPackage(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取题库套餐")
    @Parameter(name = "id", description = "套餐ID", required = true)
    @PreAuthorize("@ss.hasPermission('cms:question-package:query')")
    public CommonResult<CmsQuestionPackageRespVO> getQuestionPackage(@RequestParam("id") Long id) {
        CmsQuestionPackageDO questionPackage = questionPackageService.getQuestionPackage(id);
        return success(BeanUtils.toBean(questionPackage, CmsQuestionPackageRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获取题库套餐分页")
    @PreAuthorize("@ss.hasPermission('cms:question-package:query')")
    public CommonResult<PageResult<CmsQuestionPackageRespVO>> getQuestionPackagePage(@Validated CmsQuestionPackagePageReqVO pageReqVO) {
        PageResult<CmsQuestionPackageDO> pageResult = questionPackageService.getQuestionPackagePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsQuestionPackageRespVO.class));
    }

    @GetMapping("/list-by-column")
    @Operation(summary = "根据栏目获取题库套餐列表")
    @Parameter(name = "columnId", description = "栏目ID", required = true)
    public CommonResult<List<CmsQuestionPackageRespVO>> getQuestionPackageListByColumnId(@RequestParam("columnId") Long columnId) {
        List<CmsQuestionPackageDO> list = questionPackageService.getQuestionPackageListByColumnId(columnId);
        return success(BeanUtils.toBean(list, CmsQuestionPackageRespVO.class));
    }

}