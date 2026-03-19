package cn.iocoder.yudao.module.cms.controller.admin.siteProperty;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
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
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(sitePropertyService.createSiteProperty(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新站点自定义属性")
    @PreAuthorize("@ss.hasPermission('cms:site-property:update')")
    public CommonResult<Boolean> updateSiteProperty(@Valid @RequestBody CmsSitePropertySaveReqVO updateReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        updateReqVO.setSiteId(siteId);
        sitePropertyService.updateSiteProperty(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除站点自定义属性")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:site-property:delete')")
    public CommonResult<Boolean> deleteSiteProperty(@RequestParam("ids") List<Long> ids) {
        sitePropertyService.deleteSiteProperty(ids);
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
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsSitePropertyDO> pageResult = sitePropertyService.getSitePropertyPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsSitePropertyRespVO.class));
    }

}