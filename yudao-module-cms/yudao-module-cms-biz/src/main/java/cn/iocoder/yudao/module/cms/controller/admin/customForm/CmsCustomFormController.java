package cn.iocoder.yudao.module.cms.controller.admin.customForm;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.customForm.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import cn.iocoder.yudao.module.cms.service.customForm.CmsCustomFormService;

@Tag(name = "管理后台 - 自定义表单")
@RestController
@RequestMapping("/cms/custom-form")
@Validated
@RequiredArgsConstructor
public class CmsCustomFormController {

    private final CmsCustomFormService customFormService;

    private final CmsPublishPipeService publishPipeService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义表单")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:create')")
    public CommonResult<Long> createCustomForm(@Valid @RequestBody CmsCustomFormSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(customFormService.createCustomForm(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义表单")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:update')")
    public CommonResult<Boolean> updateCustomForm(@Valid @RequestBody CmsCustomFormSaveReqVO updateReqVO) {
        customFormService.updateCustomForm(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义表单")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:custom-form:delete')")
    public CommonResult<Boolean> deleteCustomForm(@RequestParam("ids") List<Long> ids) {
        customFormService.deleteCustomForm(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义表单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:query')")
    public CommonResult<CmsCustomFormRespVO> getCustomForm(@RequestParam("id") Long id) {
        CmsCustomFormDO customForm = customFormService.getCustomForm(id);
        CmsCustomFormRespVO respVO = BeanUtils.toBean(customForm, CmsCustomFormRespVO.class);
        List<Map<String, String>> templates = this.publishPipeService.getPublishPipeList(customForm.getSiteId())
                .stream().map(pp -> Map.of(
                        "name", pp.getName(),
                        "code", pp.getCode(),
                        "template", customForm.getTemplates().getOrDefault(pp.getCode(), "")
                )).toList();
        respVO.setTemplates(templates);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义表单分页")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:query')")
    public CommonResult<PageResult<CmsCustomFormRespVO>> getCustomFormPage(@Valid CmsCustomFormPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsCustomFormDO> pageResult = customFormService.getCustomFormPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsCustomFormRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出自定义表单 Excel")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCustomFormExcel(@Valid CmsCustomFormPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsCustomFormDO> list = customFormService.getCustomFormPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "自定义表单.xls", "数据", CmsCustomFormRespVO.class,
                        BeanUtils.toBean(list, CmsCustomFormRespVO.class));
    }


    @PutMapping("/publish")
    @Operation(summary = "发布自定义表单")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:update')")
    public CommonResult<Boolean> publish(@Valid @RequestBody List<Long> ids) {
        customFormService.publishCustomForms(ids);
        return success(true);
    }

    @PutMapping("/offline")
    @Operation(summary = "下线自定义表单")
    @PreAuthorize("@ss.hasPermission('cms:custom-form:update')")
    public CommonResult<Boolean> offline(@Valid @RequestBody List<Long> ids) throws IOException {
        customFormService.offlineCustomForms(ids);
        return success(true);
    }

}