package cn.iocoder.yudao.module.cms.service.dynamicPage;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_ErrPageLink;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 系统动态模板页面服务类
 * @date 2025/3/24 13:03
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicsPageService {

    private final Map<String, CmsDynamicPageTypeService> dynamicPageTypeMap;

    private final CmsSiteService siteService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsTemplateService templateService;

    private final StaticizeService staticizeService;

    private CmsDynamicPageTypeService getDynamicPageType(String type) {
        return dynamicPageTypeMap.get(CmsDynamicPageTypeService.BEAN_PREFIX + type);
    }

    public void generateDynamicPage(String dynamicPageType, Long siteId, String publishPipeCode, Boolean preview,
                                    Map<String, String> parameters, HttpServletResponse response)
            throws IOException {
        response.setCharacterEncoding(Charset.defaultCharset().displayName());
        response.setContentType("text/html; charset=" + Charset.defaultCharset().displayName());

        CmsSiteDO site = this.siteService.getSite(siteId);
        if (Objects.isNull(site)) {
            this.catchException("/", response, new RuntimeException("Site not found: " + siteId));
            return;
        }
        String errPageLink = PublishPipeProp_ErrPageLink.getValue(publishPipeCode, site.getPublishPipeProps());
        CmsDynamicPageTypeService dpt = this.getDynamicPageType(dynamicPageType);
        String template = this.publishPipeService.getPublishPipePropValue(dpt.getPublishPipeKey(), publishPipeCode, site.getPublishPipeProps());
        File templateFile = this.templateService.findTemplateFile(site, template, publishPipeCode);
        if (Objects.isNull(templateFile) || !templateFile.exists()) {
            this.catchException(errPageLink, response, new RuntimeException("Template not found: " + template));
            return;
        }
        long s = System.currentTimeMillis();
        try {
            // 校验输入参数
            dpt.validate(parameters);
            // 生成静态页面
            // 模板ID = 通道:站点目录:模板文件名
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, template);
            TemplateContext templateContext = new TemplateContext(templateKey, preview, publishPipeCode);
            // init template data mode
            TemplateUtils.initGlobalVariables(site, templateContext);
            // init templateType data to data mode
            templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, parameters);
            dpt.initTemplateData(parameters, templateContext);
            // staticize
            this.staticizeService.process(templateContext, response.getWriter());
            log.debug("动态模板解析，耗时：{} ms", System.currentTimeMillis() - s);
        } catch (Exception e) {
            log.error("动态模板解析失败: {}", e.getMessage());
            this.catchException(errPageLink, response, e);
        }
    }

    private void catchException(String redirectLink, HttpServletResponse response, Exception e) throws IOException {
        if (log.isDebugEnabled()) {
            e.printStackTrace(response.getWriter());
        } else {
            response.sendRedirect(redirectLink);
        }
    }
}
