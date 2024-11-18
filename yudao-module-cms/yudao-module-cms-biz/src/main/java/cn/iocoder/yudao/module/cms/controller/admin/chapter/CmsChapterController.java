package cn.iocoder.yudao.module.cms.controller.admin.chapter;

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

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.service.chapter.CmsChapterService;
/**
 * @author Lilia
 * @Description
 * @date 2024-11-18 18:16
 **/
@Tag(name = "管理后台 - 章节")
@RestController
@RequestMapping("/cms/chapter")
@Validated
public class CmsChapterController {

    @Resource
    private CmsChapterService cmsChapterService;

    @PostMapping("/create")
    @Operation(summary = "创建章节")
    @PreAuthorize("@ss.hasPermission('cms:column-chapter:create')")
    public CommonResult<Long> createChapter(@Valid @RequestBody CmsChapterSaveReqVO createReqVO) {
        return success(cmsChapterService.createChapter(createReqVO));
    }

    @PostMapping("/create-batch")
    @Operation(summary = "创建章节")
    @PreAuthorize("@ss.hasPermission('cms:column-chapter:create')")
    public CommonResult<Boolean> createChapterBatch(@Valid @RequestBody List<CmsChapterSaveReqVO> createReqVO) {
        return success(cmsChapterService.createChapterBatch(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新章节")
    @PreAuthorize("@ss.hasPermission('cms:column-chapter:update')")
    public CommonResult<Boolean> updateChapter(@Valid @RequestBody CmsChapterSaveReqVO updateReqVO) {
        cmsChapterService.updateChapter(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除章节")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:column-chapter:delete')")
    public CommonResult<Boolean> deleteChapter(@RequestParam("id") Long id) {
        cmsChapterService.deleteChapter(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得章节")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:column-chapter:query')")
    public CommonResult<CmsChapterRespVO> getColumnChapter(@RequestParam("id") Long id) {
        CmsChapterDO columnChapter = cmsChapterService.getColumnChapter(id);
        return success(BeanUtils.toBean(columnChapter, CmsChapterRespVO.class));
    }

}