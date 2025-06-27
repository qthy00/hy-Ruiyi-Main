package cn.iocoder.yudao.module.cms.controller.admin.core;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.ChineseSpelling;
import cn.iocoder.yudao.framework.security.config.SecurityProperties;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.CmsDynamicPageTypeVO;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.ContentPathRuleVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.column.ICatalogType;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.file.CmsFileService;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;
import cn.iocoder.yudao.module.cms.template.impl.SiteTemplateType;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import freemarker.template.TemplateException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.AUTHORIZATION_BEARER;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CMS_INTERNAL_UNSUPPORTED_TYPE;
import static cn.iocoder.yudao.module.cms.utils.TemplateUtils.*;

/**
 * @author Lilia
 * @Description 内容核心管理
 * @date 2025/2/21 00:46
 **/
@Slf4j
@Tag(name = "管理后台 - 核心管理")
@RestController
@RequestMapping("/cms")
@Validated
@RequiredArgsConstructor
public class CoreController {

    private final SecurityProperties securityProperties;

    private final CmsSiteService siteService;

    private final CmsTemplateService templateService;

    private final StaticizeService staticizeService;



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
    public void preview(@PathVariable("dataType") String dataType,
                        @PathVariable("dataId") Long dataId,
                        @RequestParam(value = "pp") String publishPipe,
                        @RequestParam(value = "tag", required = false) String tag,
                        @RequestParam(value = "contentType", required = false) String contentType,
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

        try {
            IInternalDataType.RequestData data = new IInternalDataType.RequestData(dataId, pageIndex, publishPipe,
                    true, paramMap);
            data.getParams().put(TemplateVariable_Token, token);
            data.getParams().put(TemplateVariable_TokenName, tokenName);
            String pageData = internalDataType.getPageData(data);
            response.getWriter().write(pageData);
        } catch (Exception e) {
            e.printStackTrace(response.getWriter());
        }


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

    @GetMapping("/ssi/virtual/")
    @Parameters({
            @Parameter(name = "sid", description = "站点ID", required = true, example = "1"),
            @Parameter(name = "pp", description = "发布通道编码", required = true, example = "default"),
            @Parameter(name = "t", description = "模板文件名", required = true, example = "index.html"),
            @Parameter(name = "pi", description = "页码", required = true, example = "1")
    })
    public void getSSIVirtualContent(@RequestParam("sid") Long siteId,
                                     @RequestParam("pp") String publishPipeCode,
                                     @RequestParam("t") String template,
                                     @RequestParam(value = "pi", required = false, defaultValue = "1") Integer pageIndex,
                                     @RequestParam Map<String, Object> params) {
        try {
            long s = System.currentTimeMillis();
            CmsSiteDO site = this.siteService.getSite(siteId);
            // 模板ID = 通道:站点目录:模板文件名
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, template);
            // 缓存
            HttpServletResponse response = ServletUtils.getResponse();
            if (response != null) {
                String templateStaticContentCache = this.templateService.getTemplateStaticContentCache(templateKey);
                if (Objects.nonNull(templateStaticContentCache)) {
                    ServletUtils.getResponse().getWriter().write(templateStaticContentCache);
                    return;
                }
                TemplateContext templateContext = new TemplateContext(templateKey, false, publishPipeCode);
                templateContext.setPageIndex(pageIndex);
                // init template data mode
                TemplateUtils.initGlobalVariables(site, templateContext);
                // init templateType data to data mode
                ITemplateType templateType = this.templateService.getTemplateType(SiteTemplateType.TypeId);
                templateType.initTemplateData(siteId, templateContext, null);
                templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, params);
                templateContext.getVariables().put(TemplateUtils.TemplateVariable_ClientType, ServletUtils.getDeviceType());
                // staticize
                response.setCharacterEncoding(Charset.defaultCharset().displayName());
                response.setContentType("text/html; charset=" + Charset.defaultCharset().displayName());
                this.staticizeService.process(templateContext, response.getWriter());
            }

            log.debug("[{}]动态区块模板解析：{}，耗时：{}", publishPipeCode, template, System.currentTimeMillis() - s);
        } catch (TemplateException | IOException e) {
            log.error("[{}]Process ssi virtual failed: {}", publishPipeCode, template);
        }
    }

    /**
     * 浏览内部数据页面
     *
     * @param dataType    内容核心数据类型ID
     * @param dataId      内容核心数据ID
     * @param publishPipe 发布通道编码
     * @param pageIndex   页码
     */
    @GetMapping("/view/{dataType}/{dataId}")
    public void browse(@PathVariable("dataType") String dataType, @PathVariable("dataId") Long dataId,
                       @RequestParam(value = "pp") String publishPipe,
                       @RequestParam(value = "pi", required = false, defaultValue = "1") Integer pageIndex)
            throws Exception {
        HttpServletResponse response = ServletUtils.getResponse();

        if (response != null) {
            response.setCharacterEncoding(Charset.defaultCharset().displayName());
            response.setContentType("text/html; charset=" + Charset.defaultCharset().displayName());
            IInternalDataType internalDataType = ContentCoreUtils.getInternalDataType(dataType);
            if(internalDataType == null) {
                throw exception(CMS_INTERNAL_UNSUPPORTED_TYPE, dataType);
            }

            IInternalDataType.RequestData data = new IInternalDataType.RequestData(dataId, pageIndex, publishPipe,
                    false, ServletUtils.getParamMap(ServletUtils.getRequest()));
            String pageData = internalDataType.getPageData(data);
            response.getWriter().write(pageData);
        }


    }


}
