package cn.iocoder.yudao.module.cms.controller.admin.core;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.ChineseSpelling;
import cn.iocoder.yudao.framework.security.config.SecurityProperties;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.CmsDynamicPageTypeVO;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.ContentPathRuleVO;
import cn.iocoder.yudao.module.cms.service.file.CmsFileService;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.AUTHORIZATION_BEARER;
import static cn.iocoder.yudao.module.cms.utils.TemplateUtils.TemplateVariable_Token;
import static cn.iocoder.yudao.module.cms.utils.TemplateUtils.TemplateVariable_TokenName;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 00:46
 **/
@Tag(name = "管理后台 - 核心管理")
@RestController
@RequestMapping("/cms")
@Validated
@RequiredArgsConstructor
public class CoreController {

    private final SecurityProperties securityProperties;

    private final CmsFileService fileService;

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
        String tokenName = securityProperties.getTokenHeader();
        Map<String, String> paramMap = ServletUtils.getParamMap(ServletUtils.getRequest());
        String token = paramMap.get(tokenName);
        int index = token.indexOf(AUTHORIZATION_BEARER + " ");
        if(index >= 0){
            token = token.substring(index + 7).trim();
        }
        response.setCharacterEncoding(Charset.defaultCharset().displayName());
        response.setContentType("text/html; charset=" + Charset.defaultCharset().displayName());
        IInternalDataType internalDataType = ContentCoreUtils.getInternalDataType(dataType);
        IInternalDataType.RequestData data = new IInternalDataType.RequestData(dataId, pageIndex, publishPipe,
                true, paramMap);
        data.getParams().put(TemplateVariable_Token, token);
        data.getParams().put(TemplateVariable_TokenName, tokenName);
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

    @GetMapping("/spelling")
    @Operation(summary = "中文字转首字母")
    @Parameter(name = "name", description = "中文名称", required = true, example = "你好")
    public CommonResult<String> getChineseCapitalizedSpellingForPath(@RequestParam("name") String name) {
        String spelling = ChineseSpelling.getCapitalizedSpelling(name).toLowerCase();
        return success(spelling);
    }

}
