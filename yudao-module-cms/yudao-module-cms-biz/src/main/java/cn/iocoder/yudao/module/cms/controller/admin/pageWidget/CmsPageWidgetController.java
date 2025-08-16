package cn.iocoder.yudao.module.cms.controller.admin.pageWidget;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.pageWidget.vo.CmsPageWidgetRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.ManualPageWidgetType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/15 06:04
 **/
@Tag(name = "管理后台 - 页面部件管理")
@RestController
@RequestMapping("/cms/page-widget")
@Validated
@RequiredArgsConstructor
public class CmsPageWidgetController {

    private final CmsPageWidgetService pageWidgetService;

    private final CmsColumnService catalogService;


    @GetMapping("/types")
    @Operation(summary = "获得页面部件类型")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:query')")
    public CommonResult<List<Map<String, String>>> getPageWidgetTypes() {
        List<Map<String, String>> result = this.pageWidgetService.getPageWidgetTypes()
                .stream()
                .map(bt -> Map.of("id", bt.getId(), "name",bt.getName()))
                .toList();
        return success(result);
    }

    @GetMapping("/page")
    @Operation(summary = "获得页面部件分页")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:query')")
    public CommonResult<PageResult<CmsPageWidgetRespVO>> getPageWidgetPage(@Valid CmsPageWidgetPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setType(ManualPageWidgetType.ID);

        PageResult<CmsPageWidgetDO> pageResult = pageWidgetService.getPageWidgetPage(pageReqVO);

        List<CmsPageWidgetRespVO> list = new ArrayList<>();
        pageResult.getList().forEach(pw -> {
            CmsPageWidgetRespVO vo = BeanUtils.toBean(pw, CmsPageWidgetRespVO.class);
            //if (IdUtils.validate(pw.getCatalogId())) {
            //    CmsColumnDO catalog = catalogService.getCatalog(pw.getCatalogId());
            //    vo.setCatalogName(catalog != null ? catalog.getName() : "未知");
            //}
            IPageWidgetType pageWidgetType = this.pageWidgetService.getPageWidgetType(vo.getType());
            vo.setRoute(pageWidgetType.getRoute());
            list.add(vo);
        });
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/get")
    @Operation(summary = "获得页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:query')")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<CmsPageWidgetRespVO> getPageWidget(@RequestParam("id") Long id) {
        CmsPageWidgetDO pageWidget = this.pageWidgetService.getPageWidget(id);
        IPageWidgetType pwt = this.pageWidgetService.getPageWidgetType(pageWidget.getType());
        CmsPageWidgetRespVO vo = pwt.getPageWidgetVO(pageWidget);

        if (IdUtils.validate(pageWidget.getCatalogId())) {
            CmsColumnDO catalog = this.catalogService.getCatalog(pageWidget.getCatalogId());
            vo.setCatalogName(catalog != null ? catalog.getName() : "未知");
        }
        return success(vo);
    }

    @PostMapping("/create")
    @Operation(summary = "创建页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:create')")
    public CommonResult<Boolean> createPageWidget(@Valid @RequestBody CmsPageWidgetSaveReqVO reqVO) {
        IPageWidgetType pwt = this.pageWidgetService.getPageWidgetType(reqVO.getType());
        reqVO.setSiteId(ServletUtils.getCurrentSite());
        CmsPageWidgetDO pageWidget = BeanUtils.toBean(reqVO, CmsPageWidgetDO.class);

        IPageWidget pw = pwt.newInstance();
        pw.setPageWidgetEntity(pageWidget);
        pw.setOperator(Objects.requireNonNull(getLoginUserId()).toString());

        if (IdUtils.validate(pageWidget.getCatalogId())) {
            CmsColumnDO catalog = this.catalogService.getCatalog(pageWidget.getCatalogId());
            pageWidget.setCatalogAncestors(catalog.getParentList());
        }
        pageWidgetService.createPageWidget(pw);
        return success(true);
    }


    @PutMapping("/update")
    @Operation(summary = "更新页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:update')")
    public CommonResult<Boolean> updatePageWidget(@Valid @RequestBody CmsPageWidgetSaveReqVO reqVO) {
        CmsPageWidgetDO pageWidget = this.pageWidgetService.getPageWidget(reqVO.getId());

        BeanUtils.copyProperties(reqVO, pageWidget);
        pageWidget.setContent(reqVO.getContentStr());

        IPageWidgetType pwt = this.pageWidgetService.getPageWidgetType(pageWidget.getType());
        IPageWidget pw = pwt.newInstance();
        pw.setPageWidgetEntity(pageWidget);
        pw.setOperator(Objects.requireNonNull(getLoginUserId()).toString());

        pageWidgetService.updatePageWidget(pw);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除页面部件")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:page-widget:delete')")
    public CommonResult<Boolean> deletePageWidget(@RequestParam("ids") List<Long> ids) {
        pageWidgetService.deletePageWidget(ids, Objects.requireNonNull(getLoginUserId()).toString());
        return success(true);
    }

    @PostMapping("/publish")
    @Operation(summary = "发布页面部件")
    @PreAuthorize("@ss.hasPermission('cms:page-widget:publish')")
    public CommonResult<Boolean> publishPageWidget(@RequestBody @NotEmpty List<Long> ids) {
        pageWidgetService.publishPageWidgets(ids, Objects.requireNonNull(getLoginUserId()).toString());
        return success(true);
    }
}
