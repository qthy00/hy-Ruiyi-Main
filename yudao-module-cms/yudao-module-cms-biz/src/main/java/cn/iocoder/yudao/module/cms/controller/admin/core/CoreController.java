package cn.iocoder.yudao.module.cms.controller.admin.core;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.CmsDynamicPageTypeVO;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.ContentPathRuleVO;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import freemarker.template.TemplateException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 00:46
 **/
@Tag(name = "管理后台 - 核心管理")
@RestController
@RequestMapping("/cms")
@Validated
public class CoreController {

    @GetMapping("/dynamic-page-types")
    @Operation(summary = "获取系统动态模板")
    @PreAuthorize("@ss.hasPermission('cms:staticize:query')")
    public CommonResult<List<CmsDynamicPageTypeVO>> getDynamicPageTypes() {
        List<CmsDynamicPageTypeVO> list = ContentCoreUtils.getDynamicPageTypes().stream()
                .map(CmsDynamicPageTypeVO::newInstance).toList();
        return success(list);
    }

    /**
     * 预览内容核心数据页面
     *
     * @param dataType    内容核心数据类型ID
     * @param dataId      内容核心数据ID
     * @param publishPipe 发布通道编码
     * @param pageIndex   页码
     */
    @PermitAll
    @GetMapping("/preview/{dataType}/{dataId}")
    @Operation(summary = "预览内容核心数据页面")
    public void preview(@PathVariable("dataType") String dataType, @PathVariable("dataId") Long dataId,
                        @RequestParam(value = "pp") String publishPipe,
                        @RequestParam(value = "pi", required = false, defaultValue = "1") Integer pageIndex)
            throws Exception {
        HttpServletResponse response = ServletUtils.getResponse();
        if (response == null) {
            return;
        }
        response.setCharacterEncoding(Charset.defaultCharset().displayName());
        response.setContentType("text/html; charset=" + Charset.defaultCharset().displayName());
        IInternalDataType internalDataType = ContentCoreUtils.getInternalDataType(dataType);
        IInternalDataType.RequestData data = new IInternalDataType.RequestData(dataId, pageIndex, publishPipe,
                true, ServletUtils.getParamMap(ServletUtils.getRequest()));
        String pageData = internalDataType.getPageData(data);
        response.getWriter().write(pageData);
    }

    @GetMapping("/content-path-rules")
    @Operation(summary = "获取内容目录规则")
    public CommonResult<List<ContentPathRuleVO>> getContentPathRules() {
        List<ContentPathRuleVO> list = ContentCoreUtils.getContentPathRules().stream()
                .map(ContentPathRuleVO::newInstance).toList();
        return success(list);
    }
}
