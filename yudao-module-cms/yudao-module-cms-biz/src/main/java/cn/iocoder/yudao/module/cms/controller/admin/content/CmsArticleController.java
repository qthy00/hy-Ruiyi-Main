package cn.iocoder.yudao.module.cms.controller.admin.content;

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
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsArticleDO;
import cn.iocoder.yudao.module.cms.service.content.CmsArticleService;

@Tag(name = "管理后台 - 文章详情")
@RestController
@RequestMapping("/cms/article")
@Validated
public class CmsArticleController {

    @Resource
    private CmsArticleService articleService;

    @PostMapping("/create")
    @Operation(summary = "创建文章详情")
    @PreAuthorize("@ss.hasPermission('cms:article:create')")
    public CommonResult<Long> createArticle(@Valid @RequestBody CmsArticleSaveReqVO createReqVO) {
        return success(articleService.createArticle(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新文章详情")
    @PreAuthorize("@ss.hasPermission('cms:article:update')")
    public CommonResult<Boolean> updateArticle(@Valid @RequestBody CmsArticleSaveReqVO updateReqVO) {
        articleService.updateArticle(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除文章详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:article:delete')")
    public CommonResult<Boolean> deleteArticle(@RequestParam("id") Long id) {
        articleService.deleteArticle(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得文章详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:article:query')")
    public CommonResult<CmsArticleRespVO> getArticle(@RequestParam("id") Long id) {
        CmsArticleDO article = articleService.getArticle(id);
        return success(BeanUtils.toBean(article, CmsArticleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得文章详情分页")
    @PreAuthorize("@ss.hasPermission('cms:article:query')")
    public CommonResult<PageResult<CmsArticleRespVO>> getArticlePage(@Valid CmsArticlePageReqVO pageReqVO) {
        PageResult<CmsArticleDO> pageResult = articleService.getArticlePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsArticleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出文章详情 Excel")
    @PreAuthorize("@ss.hasPermission('cms:article:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportArticleExcel(@Valid CmsArticlePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsArticleDO> list = articleService.getArticlePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "文章详情.xls", "数据", CmsArticleRespVO.class,
                        BeanUtils.toBean(list, CmsArticleRespVO.class));
    }

}