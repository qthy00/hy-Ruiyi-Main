package cn.iocoder.yudao.module.cms.dynamic.controller.admin;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPagePageReqVO;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPageRespVO;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPageSaveReqVO;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.DynamicPageInitDataTypeVO;
import cn.iocoder.yudao.module.cms.dynamic.service.IDynamicPageInitData;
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

import cn.iocoder.yudao.module.cms.dynamic.dal.dataobject.CmsDynamicPageDO;
import cn.iocoder.yudao.module.cms.dynamic.service.CmsDynamicPageService;

@Tag(name = "管理后台 - 自定义动态模板页面管理")
@RestController
@RequestMapping("/cms/dynamic-page")
@Validated
@RequiredArgsConstructor
public class CmsDynamicPageController {


    private final CmsDynamicPageService dynamicPageService;


    private final List<IDynamicPageInitData> initDataTypes;

    @PostMapping("/create")
    @Operation(summary = "创建自定动态模板页面")
    @PreAuthorize("@ss.hasPermission('cms:dynamic-page:create')")
    public CommonResult<Long> createDynamicPage(@Valid @RequestBody CmsDynamicPageSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(dynamicPageService.createDynamicPage(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定动态模板页面")
    @PreAuthorize("@ss.hasPermission('cms:dynamic-page:update')")
    public CommonResult<Boolean> updateDynamicPage(@Valid @RequestBody CmsDynamicPageSaveReqVO updateReqVO) {
        dynamicPageService.updateDynamicPage(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定动态模板页面")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:dynamic-page:delete')")
    public CommonResult<Boolean> deleteDynamicPage(@RequestParam("ids") List<Long> ids) {
        dynamicPageService.deleteDynamicPage(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定动态模板页面")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:dynamic-page:query')")
    public CommonResult<CmsDynamicPageRespVO> getDynamicPage(@RequestParam("id") Long id) {
        CmsDynamicPageDO dynamicPage = dynamicPageService.getDynamicPage(id);
        return success(BeanUtils.toBean(dynamicPage, CmsDynamicPageRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定动态模板页面")
    @PreAuthorize("@ss.hasPermission('cms:dynamic-page:query')")
    public CommonResult<PageResult<CmsDynamicPageRespVO>> getDynamicPagePage(@Valid CmsDynamicPagePageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsDynamicPageDO> pageResult = dynamicPageService.getDynamicPagePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsDynamicPageRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出自定动态模板页面 Excel")
    @PreAuthorize("@ss.hasPermission('cms:dynamic-page:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDynamicPageExcel(@Valid CmsDynamicPagePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsDynamicPageDO> list = dynamicPageService.getDynamicPagePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "自定动态模板页面.xls", "数据", CmsDynamicPageRespVO.class,
                        BeanUtils.toBean(list, CmsDynamicPageRespVO.class));
    }


    @GetMapping("/init_data_types")
    @Operation(summary = "初始化数据类型")
    @PreAuthorize("@ss.hasPermission('cms:dynamic-page:query')")
    public CommonResult<List<DynamicPageInitDataTypeVO>> getInitDataTypes() {
        List<DynamicPageInitDataTypeVO> list = initDataTypes.stream()
                .map(DynamicPageInitDataTypeVO::newInstance).toList();
        return success(list);
    }

}