package cn.iocoder.yudao.module.cms.controller.admin.advertisement;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.AdSpacePageWidgetType;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class CmsPageWidgetController {


    private final CmsPageWidgetService pageWidgetService;

    private final AdSpacePageWidgetType pageWidgetType;

    private final CmsColumnService catalogService;

    @PostMapping("/create")
    @Operation(summary = "创建页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:create')")
    public CommonResult<Boolean> createPageWidget(@Valid @RequestBody CmsPageWidgetSaveReqVO createReqVO) {
        createReqVO.setSiteId(ServletUtils.getCurrentSite());
        createReqVO.setType(pageWidgetType.getId());
        pageWidgetService.createPageWidget(createReqVO);
        return success(true);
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
    public CommonResult<AdSpaceVO> getPageWidget(@RequestParam("id") Long id) {
        CmsPageWidgetDO pageWidget = pageWidgetService.getPageWidget(id);
        AdSpaceVO vo = (AdSpaceVO) pageWidgetType.getPageWidgetVO(pageWidget);
        CmsColumnDO catalog = catalogService.getCatalog(pageWidget.getCatalogId());
        vo.setCatalogName(catalog != null ? catalog.getName() : "未知");
        return success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "获得页面部件分页")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:query')")
    public CommonResult<PageResult<AdSpaceVO>> getPageWidgetPage(@Valid CmsPageWidgetPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setType(AdSpacePageWidgetType.ID);
        PageResult<CmsPageWidgetDO> pageResult = pageWidgetService.getPageWidgetPage(pageReqVO);
        List<AdSpaceVO> list = new ArrayList<>();
        pageResult.getList().forEach(pw -> {
            AdSpaceVO vo = (AdSpaceVO) pageWidgetType.getPageWidgetVO(pw);
            if (pw.getCatalogId() > 0) {
                CmsColumnDO catalog = catalogService.getCatalog(pw.getCatalogId());
                vo.setCatalogName(catalog != null ? catalog.getName() : "未知");
            }
            list.add(vo);
        });
        return success(new PageResult<>(list, pageResult.getTotal()));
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


    @PostMapping("/publish")
    @Operation(summary = "发布页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:publish')")
    public CommonResult<Boolean> publishPageWidgets(@RequestBody List<Long> adSpaceIds) {
        pageWidgetService.publishPageWidgets(adSpaceIds);
        return success(true);
    }
}