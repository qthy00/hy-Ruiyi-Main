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
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.SitePropertyCateDO;
import cn.iocoder.yudao.module.cms.service.siteProperty.SitePropertyCateService;

@Tag(name = "管理后台 - 站点属性分类")
@RestController
@RequestMapping("/cms/site-property-cate")
@Validated
public class SitePropertyCateController {

    @Resource
    private SitePropertyCateService sitePropertyCateService;

    @PostMapping("/create")
    @Operation(summary = "创建站点属性分类")
    @PreAuthorize("@ss.hasPermission('cms:site-property:create')")
    public CommonResult<Long> createSitePropertyCate(@Valid @RequestBody SitePropertyCateSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(sitePropertyCateService.createSitePropertyCate(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新站点属性分类")
    @PreAuthorize("@ss.hasPermission('cms:site-property:update')")
    public CommonResult<Boolean> updateSitePropertyCate(@Valid @RequestBody SitePropertyCateSaveReqVO updateReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        updateReqVO.setSiteId(siteId);
        sitePropertyCateService.updateSitePropertyCate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除站点属性分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:site-property:delete')")
    public CommonResult<Boolean> deleteSitePropertyCate(@RequestParam("id") Long id) {
        sitePropertyCateService.deleteSitePropertyCate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得站点属性分类")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:site-property:query')")
    public CommonResult<SitePropertyCateRespVO> getSitePropertyCate(@RequestParam("id") Long id) {
        SitePropertyCateDO sitePropertyCate = sitePropertyCateService.getSitePropertyCate(id);
        return success(BeanUtils.toBean(sitePropertyCate, SitePropertyCateRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得站点属性分类列表")
    @PreAuthorize("@ss.hasPermission('cms:site-property:query')")
    public CommonResult<List<SitePropertyCateRespVO>> getSitePropertyCatePage() {
        Long siteId = ServletUtils.getCurrentSite();
        List<SitePropertyCateDO> result = sitePropertyCateService.getSitePropertyCateList(siteId);
        return success(BeanUtils.toBean(result, SitePropertyCateRespVO.class));
    }


}