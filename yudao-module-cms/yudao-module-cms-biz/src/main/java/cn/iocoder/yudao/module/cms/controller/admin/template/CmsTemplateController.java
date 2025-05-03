package cn.iocoder.yudao.module.cms.controller.admin.template;

import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import org.apache.commons.io.FileUtils;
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

    @Resource
    private StaticizeService staticizeService;

    @Resource
    private CmsPublishPipeService publishPipeService;

    @PostMapping("/create")
    @Operation(summary = "创建模板文件")
    @PreAuthorize("@ss.hasPermission('cms:template:create')")
    public CommonResult<Long> createTemplate(@Valid @RequestBody CmsTemplateSaveReqVO createReqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(templateService.createTemplate(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新模板文件信息")
    @PreAuthorize("@ss.hasPermission('cms:template:update')")
    public CommonResult<Boolean> updateTemplate(@Valid @RequestBody CmsTemplateSaveReqVO updateReqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        updateReqVO.setSiteId(siteId);
        templateService.updateTemplate(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-content")
    @Operation(summary = "更新模板文件内容")
    @PreAuthorize("@ss.hasPermission('cms:template:update')")
    public CommonResult<Boolean> updateTemplateContent(@Valid @RequestBody CmsTemplateSaveReqVO updateReqVO) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        updateReqVO.setSiteId(siteId);
        templateService.updateTemplateContent(updateReqVO);
        return success(true);
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除模板文件")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:template:delete')")
    public CommonResult<Boolean> deleteTemplate(@RequestParam("ids") List<Long> ids) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        templateService.deleteTemplates(ids, siteId);
        return success(true);
    }

    @GetMapping("/clear-cache")
    @Operation(summary = "清理模板缓存")
    @PreAuthorize("@ss.hasPermission('cms:template:delete')")
    public CommonResult<Boolean> clearTemplateCache() {
        staticizeService.clearTemplateCache();
        return success(true);
    }

    @DeleteMapping("/clear-include-cache")
    @Operation(summary = "清理模板缓存")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:template:delete')")
    public CommonResult<Boolean> clearIncludeCache(@RequestParam("ids") List<Long> ids) {
        Long siteId = ServletUtils.getCurrentSite();
        templateService.clearIncludeCache(ids, siteId);
        return success(true);
    }


    @GetMapping("/get")
    @Operation(summary = "获得模板管理")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:template:query')")
    public CommonResult<CmsTemplateRespVO> getTemplate(@RequestParam("id") Long id) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsTemplateDO template = templateService.getTemplate(id, siteId);
        CmsTemplateRespVO respVO = BeanUtils.toBean(template, CmsTemplateRespVO.class);
        respVO.setFilesizeName(FileUtils.byteCountToDisplaySize(respVO.getFilesize()));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得模板管理分页")
    @PreAuthorize("@ss.hasPermission('cms:template:query')")
    public CommonResult<PageResult<CmsTemplateRespVO>> getTemplatePage(@Valid CmsTemplatePageReqVO pageReqVO) {
        if(!IdUtils.validate(pageReqVO.getSiteId())) {
            pageReqVO.setSiteId(ServletUtils.getCurrentSite());
        }
        PageResult<CmsTemplateDO> pageResult = templateService.getTemplatePage(pageReqVO);
        PageResult<CmsTemplateRespVO> respVO = BeanUtils.toBean(pageResult, CmsTemplateRespVO.class);
        if (respVO.getList() != null) {
            respVO.getList().forEach(item -> {
                item.setFilesizeName(FileUtils.byteCountToDisplaySize(item.getFilesize()));
                item.setPublishPipeName(publishPipeService.getPublishPipeName(item.getPublishPipeCode(), pageReqVO.getSiteId()));
            });
        }
        return success(respVO);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出模板管理 Excel")
    @PreAuthorize("@ss.hasPermission('cms:template:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTemplateExcel(@Valid CmsTemplatePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsTemplateDO> list = templateService.getTemplatePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "模板管理.xls", "数据", CmsTemplateRespVO.class,
                        BeanUtils.toBean(list, CmsTemplateRespVO.class));
    }

}