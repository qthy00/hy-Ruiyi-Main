package cn.iocoder.yudao.module.cms.controller.admin.template;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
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

import cn.iocoder.yudao.module.cms.controller.admin.template.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.template.CmsTemplateDO;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;

@Tag(name = "管理后台 - 模板管理")
@RestController
@RequestMapping("/cms/template")
@Validated
public class CmsTemplateController {

    @Resource
    private CmsTemplateService templateService;

    @PostMapping("/create")
    @Operation(summary = "创建模板管理")
    @PreAuthorize("@ss.hasPermission('cms:template:create')")
    public CommonResult<Long> createTemplate(@Valid @RequestBody CmsTemplateSaveReqVO createReqVO) {
        return success(templateService.createTemplate(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新模板管理")
    @PreAuthorize("@ss.hasPermission('cms:template:update')")
    public CommonResult<Boolean> updateTemplate(@Valid @RequestBody CmsTemplateSaveReqVO updateReqVO) {
        templateService.updateTemplate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除模板管理")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:template:delete')")
    public CommonResult<Boolean> deleteTemplate(@RequestParam("id") Long id) {
        templateService.deleteTemplate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得模板管理")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:template:query')")
    public CommonResult<CmsTemplateRespVO> getTemplate(@RequestParam("id") Long id) {
        CmsTemplateDO template = templateService.getTemplate(id);
        return success(BeanUtils.toBean(template, CmsTemplateRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得模板管理分页")
    @PreAuthorize("@ss.hasPermission('cms:template:query')")
    public CommonResult<PageResult<CmsTemplateRespVO>> getTemplatePage(@Valid CmsTemplatePageReqVO pageReqVO) {
        PageResult<CmsTemplateDO> pageResult = templateService.getTemplatePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsTemplateRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出模板管理 Excel")
    @PreAuthorize("@ss.hasPermission('cms:template:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTemplateExcel(@Valid CmsTemplatePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsTemplateDO> list = templateService.getTemplatePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "模板管理.xls", "数据", CmsTemplateRespVO.class,
                        BeanUtils.toBean(list, CmsTemplateRespVO.class));
    }

}