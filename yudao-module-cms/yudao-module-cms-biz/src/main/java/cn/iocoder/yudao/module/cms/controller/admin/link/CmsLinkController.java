package cn.iocoder.yudao.module.cms.controller.admin.link;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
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
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import cn.iocoder.yudao.module.cms.service.link.CmsLinkService;

@Tag(name = "管理后台 - 网站友链配置")
@RestController
@RequestMapping("/cms/link")
@Validated
@RequiredArgsConstructor
public class CmsLinkController {

    private final CmsLinkService linkService;

    @PostMapping("/create")
    @Operation(summary = "创建网站友链配置")
    @PreAuthorize("@ss.hasPermission('cms:link:create')")
    public CommonResult<Long> createLink(@Valid @RequestBody CmsLinkSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(linkService.createLink(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新网站友链配置")
    @PreAuthorize("@ss.hasPermission('cms:link:update')")
    public CommonResult<Boolean> updateLink(@Valid @RequestBody CmsLinkSaveReqVO updateReqVO) {
        linkService.updateLink(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除网站友链配置")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:link:delete')")
    public CommonResult<Boolean> deleteLink(@RequestParam("ids") List<Long> ids) {
        linkService.deleteLink(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得网站友链配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:link:query')")
    public CommonResult<CmsLinkRespVO> getLink(@RequestParam("id") Long id) {
        CmsLinkDO link = linkService.getLink(id);
        return success(BeanUtils.toBean(link, CmsLinkRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得网站友链分页")
    @PreAuthorize("@ss.hasPermission('cms:link:query')")
    public CommonResult<PageResult<CmsLinkRespVO>> getLinkPage(@Valid CmsLinkPageReqVO pageReqVO) {
        PageResult<CmsLinkDO> pageResult = linkService.getLinkPage(pageReqVO);
        PageResult<CmsLinkRespVO> respVO = BeanUtils.toBean(pageResult, CmsLinkRespVO.class);
        if(!pageResult.getList().isEmpty()){
            respVO.getList().forEach(item -> {
                if(item.getLogo() != null && !item.getLogo().isEmpty()){
                    item.setSrc(InternalUrlUtils.getActualPreviewUrl(item.getLogo()));
                }
            });
        }
        return success(respVO);
    }


    @GetMapping("/export-excel")
    @Operation(summary = "导出网站友链配置 Excel")
    @PreAuthorize("@ss.hasPermission('cms:link:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportLinkExcel(@Valid CmsLinkPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsLinkDO> list = linkService.getLinkPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "网站友链配置.xls", "数据", CmsLinkRespVO.class,
                        BeanUtils.toBean(list, CmsLinkRespVO.class));
    }

}