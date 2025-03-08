package cn.iocoder.yudao.module.cms.controller.admin.content;

import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.IArticleBodyFormat;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_EditorCss;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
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

@Tag(name = "管理后台 - 文章控制器")
@RestController
@RequestMapping("/cms/article")
@RequiredArgsConstructor
public class CmsArticleController {

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final List<IArticleBodyFormat> articleBodyFormatList;


    @GetMapping("/editor_css")
    @Operation(summary = "获得文章编辑器Css")
    @Parameter(name = "catalogId", description = "栏目编号")
    public CommonResult<Map<String, String>> getEditorCss(@RequestParam("catalogId") Long catalogId) {
        CmsColumnDO catalog = catalogService.getCatalog(catalogId);
        CmsSiteDO site = siteService.getSite(catalog.getSiteId());
        Map<String, String> data = new HashMap<>();

        publishPipeService.getPublishPipeList(site.getId()).forEach(pp -> {
            String value = PublishPipeProp_EditorCss.getValue(pp.getCode(),
                    catalog.getPublishPipeProps(), site.getPublishPipeProps());
            if (StringUtils.isNotEmpty(value)) {
                value = CmsConfig.getResourcePreviewPrefix() + value;
            }
            data.put(pp.getCode(), value);
        });
        return success(data);
    }


    @GetMapping("/formats")
    @Operation(summary = "获得文章格式类型")
    public CommonResult<List<ArticleBodyFormat>> getArticleBodyFormats() {

        List<ArticleBodyFormat> list = this.articleBodyFormatList.stream()
                .map(item -> new ArticleBodyFormat()
                        .setId(item.getId())
                        .setName(item.getName()))
                .toList();
        return success(list);
    }

    @Data
    public static class ArticleBodyFormat {
        private String id;
        private String name;
    }

}