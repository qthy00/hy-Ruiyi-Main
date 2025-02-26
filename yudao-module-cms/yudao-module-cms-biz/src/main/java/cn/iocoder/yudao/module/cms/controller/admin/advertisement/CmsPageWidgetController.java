package cn.iocoder.yudao.module.cms.controller.admin.advertisement;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.AdSpacePageWidgetType;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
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

import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;

@Tag(name = "管理后台 - 广告位页面部件管理")
@RestController
@RequestMapping("/cms/page-widget")
@Validated
public class CmsPageWidgetController {

    @Resource
    private CmsPageWidgetService pageWidgetService;

    @Resource
    private AdSpacePageWidgetType pageWidgetType;

    @PostMapping("/create")
    @Operation(summary = "创建页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:create')")
    public CommonResult<Long> createPageWidget(@Valid @RequestBody CmsPageWidgetSaveReqVO createReqVO) {
        createReqVO.setSiteId(ServletUtils.getCurrentSite());
        return success(pageWidgetService.createPageWidget(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:update')")
    public CommonResult<Boolean> updatePageWidget(@Valid @RequestBody CmsPageWidgetSaveReqVO updateReqVO) {
        pageWidgetService.updatePageWidget(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除页面部件")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:page-widget:delete')")
    public CommonResult<Boolean> deletePageWidget(@RequestParam("id") Long id) {
        pageWidgetService.deletePageWidget(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得页面部件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:query')")
    public CommonResult<CmsPageWidgetRespVO> getPageWidget(@RequestParam("id") Long id) {
        CmsPageWidgetDO pageWidget = pageWidgetService.getPageWidget(id);
        return success(BeanUtils.toBean(pageWidget, CmsPageWidgetRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得页面部件分页")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:query')")
    public CommonResult<PageResult<CmsPageWidgetRespVO>> getPageWidgetPage(@Valid CmsPageWidgetPageReqVO pageReqVO) {
        PageResult<CmsPageWidgetDO> pageResult = pageWidgetService.getPageWidgetPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsPageWidgetRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出页面部件 Excel")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPageWidgetExcel(@Valid CmsPageWidgetPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsPageWidgetDO> list = pageWidgetService.getPageWidgetPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "页面部件.xls", "数据", CmsPageWidgetRespVO.class,
                        BeanUtils.toBean(list, CmsPageWidgetRespVO.class));
    }

}