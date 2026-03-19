package cn.iocoder.yudao.module.cms.controller.admin.advertisement;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.pageWidget.vo.CmsPageWidgetRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.AdSpacePageWidgetType;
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
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;

@Tag(name = "管理后台 - 广告位页面部件管理")
@RestController
@RequestMapping("/cms/ad-space")
@Validated
@RequiredArgsConstructor
public class CmsAdSpaceController {

    private final CmsPageWidgetService pageWidgetService;

    private final AdSpacePageWidgetType pageWidgetType;

    private final CmsColumnService catalogService;

    @GetMapping("/page")
    @Operation(summary = "获得广告页面部件分页")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:query')")
    public CommonResult<PageResult<AdSpaceVO>> getPageWidgetPage(@Valid CmsPageWidgetPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setType(AdSpacePageWidgetType.ID);
        PageResult<CmsPageWidgetDO> pageResult = pageWidgetService.getPageWidgetPage(pageReqVO);
        List<AdSpaceVO> list = new ArrayList<>();
        pageResult.getList().forEach(pw -> {
            AdSpaceVO vo = (AdSpaceVO) pageWidgetType.getPageWidgetVO(pw);
            if (IdUtils.validate(pw.getCatalogId())) {
                CmsColumnDO catalog = catalogService.getCatalog(pw.getCatalogId());
                vo.setCatalogName(catalog != null ? catalog.getName() : "未知");
            }
            list.add(vo);
        });
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/get")
    @Operation(summary = "获得广告页面部件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:query')")
    public CommonResult<AdSpaceVO> getPageWidget(@RequestParam("id") Long id) {
        CmsPageWidgetDO pageWidget = pageWidgetService.getPageWidget(id);
        AdSpaceVO vo = (AdSpaceVO) pageWidgetType.getPageWidgetVO(pageWidget);
        CmsColumnDO catalog = catalogService.getCatalog(pageWidget.getCatalogId());
        vo.setCatalogName(catalog != null ? catalog.getName() : "未知");
        return success(vo);
    }

    @PostMapping("/create")
    @Operation(summary = "创建广告页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:create')")
    public CommonResult<Boolean> createPageWidget(@Valid @RequestBody CmsPageWidgetSaveReqVO reqVO) {
        reqVO.setSiteId(ServletUtils.getCurrentSite());
        reqVO.setType(pageWidgetType.getId());
        CmsPageWidgetDO pageWidget = BeanUtils.toBean(reqVO, CmsPageWidgetDO.class);
        IPageWidget pw = pageWidgetType.newInstance();
        pw.setPageWidgetEntity(pageWidget);
        pw.setOperator(Objects.requireNonNull(getLoginUserId()).toString());
        pageWidgetService.createPageWidget(pw);
        return success(true);
    }

    @PutMapping("/update")
    @Operation(summary = "更新广告页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:update')")
    public CommonResult<Boolean> updatePageWidget(@Valid @RequestBody CmsPageWidgetSaveReqVO reqVO) {
        CmsPageWidgetDO pageWidget = BeanUtils.toBean(reqVO, CmsPageWidgetDO.class);
        IPageWidget pw = pageWidgetType.newInstance();
        pw.setPageWidgetEntity(pageWidget);
        pw.setOperator(Objects.requireNonNull(getLoginUserId()).toString());
        pageWidgetService.updatePageWidget(pw);
        return success(true);
    }


    @DeleteMapping("/delete")
    @Operation(summary = "删除广告页面部件")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:page-widget:delete')")
    public CommonResult<Boolean> deletePageWidget(@RequestParam("ids") List<Long> ids) {
        pageWidgetService.deletePageWidget(ids, Objects.requireNonNull(getLoginUserId()).toString());
        return success(true);
    }



    @PostMapping("/publish")
    @Operation(summary = "发布广告页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:publish')")
    public CommonResult<Boolean> publishPageWidgets(@RequestBody List<Long> adSpaceIds) {
        pageWidgetService.publishPageWidgets(adSpaceIds, Objects.requireNonNull(getLoginUserId()).toString());
        return success(true);
    }
}