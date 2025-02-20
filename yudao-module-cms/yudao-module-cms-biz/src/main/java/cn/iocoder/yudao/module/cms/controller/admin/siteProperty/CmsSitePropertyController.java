package cn.iocoder.yudao.module.cms.controller.admin.siteProperty;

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

import cn.iocoder.yudao.module.cms.controller.admin.siteProperty.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.module.cms.service.siteProperty.CmsSitePropertyService;

@Tag(name = "管理后台 - 站点自定义属性")
@RestController
@RequestMapping("/cms/site-property")
@Validated
public class CmsSitePropertyController {

    @Resource
    private CmsSitePropertyService sitePropertyService;

    @PostMapping("/create")
    @Operation(summary = "创建站点自定义属性")
    @PreAuthorize("@ss.hasPermission('cms:site-property:create')")
    public CommonResult<Long> createSiteProperty(@Valid @RequestBody CmsSitePropertySaveReqVO createReqVO) {
        return success(sitePropertyService.createSiteProperty(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新站点自定义属性")
    @PreAuthorize("@ss.hasPermission('cms:site-property:update')")
    public CommonResult<Boolean> updateSiteProperty(@Valid @RequestBody CmsSitePropertySaveReqVO updateReqVO) {
        sitePropertyService.updateSiteProperty(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除站点自定义属性")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:site-property:delete')")
    public CommonResult<Boolean> deleteSiteProperty(@RequestParam("id") Long id) {
        sitePropertyService.deleteSiteProperty(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得站点自定义属性")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:site-property:query')")
    public CommonResult<CmsSitePropertyRespVO> getSiteProperty(@RequestParam("id") Long id) {
        CmsSitePropertyDO siteProperty = sitePropertyService.getSiteProperty(id);
        return success(BeanUtils.toBean(siteProperty, CmsSitePropertyRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得站点自定义属性分页")
    @PreAuthorize("@ss.hasPermission('cms:site-property:query')")
    public CommonResult<PageResult<CmsSitePropertyRespVO>> getSitePropertyPage(@Valid CmsSitePropertyPageReqVO pageReqVO) {
        PageResult<CmsSitePropertyDO> pageResult = sitePropertyService.getSitePropertyPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsSitePropertyRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出站点自定义属性 Excel")
    @PreAuthorize("@ss.hasPermission('cms:site-property:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSitePropertyExcel(@Valid CmsSitePropertyPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsSitePropertyDO> list = sitePropertyService.getSitePropertyPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "站点自定义属性.xls", "数据", CmsSitePropertyRespVO.class,
                        BeanUtils.toBean(list, CmsSitePropertyRespVO.class));
    }

}