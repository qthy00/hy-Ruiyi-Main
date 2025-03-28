package cn.iocoder.yudao.module.cms.controller.admin.link;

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

import cn.iocoder.yudao.module.cms.controller.admin.link.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkGroupDO;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkGroupService;

@Tag(name = "管理后台 - 友链分组")
@RestController
@RequestMapping("/cms/link-group")
@Validated
public class CmsLinkGroupController {

    @Resource
    private CmsLinkGroupService linkGroupService;

    @PostMapping("/create")
    @Operation(summary = "创建友链分组")
    @PreAuthorize("@ss.hasPermission('cms:link-group:create')")
    public CommonResult<Long> createLinkGroup(@Valid @RequestBody CmsLinkGroupSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(linkGroupService.createLinkGroup(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新友链分组")
    @PreAuthorize("@ss.hasPermission('cms:link-group:update')")
    public CommonResult<Boolean> updateLinkGroup(@Valid @RequestBody CmsLinkGroupSaveReqVO updateReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        updateReqVO.setSiteId(siteId);
        linkGroupService.updateLinkGroup(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除友链分组")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:link-group:delete')")
    public CommonResult<Boolean> deleteLinkGroup(@RequestParam("ids") List<Long> ids) {
        linkGroupService.deleteLinkGroup(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得友链分组")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:link-group:query')")
    public CommonResult<CmsLinkGroupRespVO> getLinkGroup(@RequestParam("id") Long id) {
        CmsLinkGroupDO linkGroup = linkGroupService.getLinkGroup(id);
        return success(BeanUtils.toBean(linkGroup, CmsLinkGroupRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得友链分组分页")
    @PreAuthorize("@ss.hasPermission('cms:link-group:query')")
    public CommonResult<PageResult<CmsLinkGroupRespVO>> getLinkGroupPage(@Valid CmsLinkGroupPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<CmsLinkGroupDO> pageResult = linkGroupService.getLinkGroupPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsLinkGroupRespVO.class));
    }


    @GetMapping("/export-excel")
    @Operation(summary = "导出友链分组 Excel")
    @PreAuthorize("@ss.hasPermission('cms:link-group:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportLinkGroupExcel(@Valid CmsLinkGroupPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsLinkGroupDO> list = linkGroupService.getLinkGroupPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "友链分组.xls", "数据", CmsLinkGroupRespVO.class,
                        BeanUtils.toBean(list, CmsLinkGroupRespVO.class));
    }

}