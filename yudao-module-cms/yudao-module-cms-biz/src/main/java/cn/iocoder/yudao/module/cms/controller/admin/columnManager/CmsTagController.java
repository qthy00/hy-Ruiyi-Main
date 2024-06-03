package cn.iocoder.yudao.module.cms.controller.admin.columnManager;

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

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import cn.iocoder.yudao.module.cms.service.columnManager.CmsTagService;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:15
 **/
@Tag(name = "管理后台 - 标签")
@RestController
@RequestMapping("/cms/info-exam-subject")
@Validated
public class CmsTagController {

    @Resource
    private CmsTagService cmsTagService;

    @PostMapping("/create")
    @Operation(summary = "创建标签")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:create')")
    public CommonResult<Long> createTags(@Valid @RequestBody CmsTagSaveReqVO createReqVO) {
        return success(cmsTagService.createTags(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新标签")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:update')")
    public CommonResult<Boolean> updateTags(@Valid @RequestBody CmsTagSaveReqVO updateReqVO) {
        cmsTagService.updateTags(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除标签")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:delete')")
    public CommonResult<Boolean> deleteTags(@RequestParam("id") Long id) {
        cmsTagService.deleteTags(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得标签")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:query')")
    public CommonResult<CmsTagRespVO> getTags(@RequestParam("id") Long id) {
        CmsTagDO tags = cmsTagService.getTags(id);
        return success(BeanUtils.toBean(tags, CmsTagRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得标签分页")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:query')")
    public CommonResult<PageResult<CmsTagRespVO>> getTagsPage(@Valid CmsTagPageReqVO pageReqVO) {
        PageResult<CmsTagDO> pageResult = cmsTagService.getTagsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsTagRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出标签 Excel")
    @PreAuthorize("@ss.hasPermission('cms:info-exam-subject:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTagsExcel(@Valid CmsTagPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsTagDO> list = cmsTagService.getTagsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "标签.xls", "数据", CmsTagRespVO.class,
                        BeanUtils.toBean(list, CmsTagRespVO.class));
    }

}