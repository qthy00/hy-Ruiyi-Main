package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.iocoder.yudao.module.cms.service.content.IContentType;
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

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;

@Tag(name = "管理后台 - 内容信息")
@RestController
@RequestMapping("/cms/content")
@Validated
public class CmsContentController {

    @Resource
    private CmsContentService contentService;
    //@Resource
    //private List<IContentType> contentTypes;

    //@GetMapping("/types")
    //@Operation(summary = "获得内容类型数据")
    //@PreAuthorize("@ss.hasPermission('cms:content:query')")
    //public CommonResult<List<Map<String, String>>> getCatalogTypes() {
    //    List<Map<String, String>> list = this.contentTypes.stream()
    //            .map(t -> Map.of("id", t.getId(), "name", t.getName()))
    //            .toList();
    //    return success(list);
    //}

    @PostMapping("/create")
    @Operation(summary = "创建内容信息")
    @PreAuthorize("@ss.hasPermission('cms:content:create')")
    public CommonResult<Long> createContent(@Valid @RequestBody CmsContentSaveReqVO createReqVO) {
        return success(contentService.createContent(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新内容信息")
    @PreAuthorize("@ss.hasPermission('cms:content:update')")
    public CommonResult<Boolean> updateContent(@Valid @RequestBody CmsContentSaveReqVO updateReqVO) {
        contentService.updateContent(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内容信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:content:delete')")
    public CommonResult<Boolean> deleteContent(@RequestParam("id") Long id) {
        contentService.deleteContent(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得内容信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<CmsContentRespVO> getContent(@RequestParam("id") Long id) {
        CmsContentDO content = contentService.getContent(id);
        return success(BeanUtils.toBean(content, CmsContentRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得内容信息分页")
    @PreAuthorize("@ss.hasPermission('cms:content:query')")
    public CommonResult<PageResult<CmsContentRespVO>> getContentPage(@Valid CmsContentPageReqVO pageReqVO) {
        PageResult<CmsContentDO> pageResult = contentService.getContentPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsContentRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出内容信息 Excel")
    @PreAuthorize("@ss.hasPermission('cms:content:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportContentExcel(@Valid CmsContentPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsContentDO> list = contentService.getContentPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "内容信息.xls", "数据", CmsContentRespVO.class,
                        BeanUtils.toBean(list, CmsContentRespVO.class));
    }

}