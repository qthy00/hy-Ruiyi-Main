package cn.iocoder.yudao.module.cms.controller.admin.resource;


import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import org.apache.commons.lang3.StringUtils;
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

import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;

@Tag(name = "管理后台 - CMS资源")
@RestController
@RequestMapping("/cms/resource")
@Validated
public class CmsResourceController {

    @Resource
    private CmsResourceService resourceService;

    @GetMapping("/types")
    @Operation(summary = "获取资源类型")
    public CommonResult<List<Map<String, String>>> getResourceTypes() {
        if (ContentCoreUtils.getResourceTypes().isEmpty()) {
            return success(new ArrayList<>());
        }
        List<Map<String, String>> list = ContentCoreUtils.getResourceTypes().stream()
                .map(rt -> Map.of(
                        "id", rt.getId(),
                        "name", rt.getName(),
                        "accepts", StringUtils.join(rt.getUsableSuffix(),","))
                ).toList();
        return success(list);
    }

    @PostMapping("/create")
    @Operation(summary = "创建CMS资源")
    @PreAuthorize("@ss.hasPermission('cms:resource:create')")
    public CommonResult<Long> createResource(@Valid @RequestBody CmsResourceSaveReqVO createReqVO) {
        CmsResourceDO resource = resourceService.createResource(createReqVO);
        return success(resource.getId());
    }

    @PutMapping("/update")
    @Operation(summary = "更新CMS资源")
    @PreAuthorize("@ss.hasPermission('cms:resource:update')")
    public CommonResult<Boolean> updateResource(@Valid @RequestBody CmsResourceSaveReqVO updateReqVO) {
        resourceService.updateResource(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除CMS资源")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:resource:delete')")
    public CommonResult<Boolean> deleteResource(@RequestParam("id") Long id) {
        resourceService.deleteResource(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得CMS资源")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:resource:query')")
    public CommonResult<CmsResourceRespVO> getResource(@RequestParam("id") Long id) {
        CmsResourceDO resource = resourceService.getResource(id);
        return success(BeanUtils.toBean(resource, CmsResourceRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得CMS资源分页")
    @PreAuthorize("@ss.hasPermission('cms:resource:query')")
    public CommonResult<PageResult<CmsResourceRespVO>> getResourcePage(@Valid CmsResourcePageReqVO pageReqVO) {
        PageResult<CmsResourceDO> pageResult = resourceService.getResourcePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsResourceRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出CMS资源 Excel")
    @PreAuthorize("@ss.hasPermission('cms:resource:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportResourceExcel(@Valid CmsResourcePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsResourceDO> list = resourceService.getResourcePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "CMS资源.xls", "数据", CmsResourceRespVO.class,
                        BeanUtils.toBean(list, CmsResourceRespVO.class));
    }

}