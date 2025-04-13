package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.CmsPageWidgetPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.fixed.PageWidgetStatus;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableSSIProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.utils.PageWidgetUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;

import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import freemarker.core.Environment;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateModel;
import freemarker.template.TemplateNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.INCLUDE_TEMPLATE_NOT_FOUND;

/**
 * @author Lilia
 * @Description 页面部件引用标签
 * @date 2025/3/2 20:28
 **/
@RequiredArgsConstructor
@Component
public class CmsPageWidgetTag extends AbstractTag {

    public final static String TAG_NAME = "cms_page_widget";
    public final static String NAME = "页面部件引用标签";
    public final static String DESC = "引用页面部件内容，支持ssi引用标签";
    public final static String ATTR_USAGE_CODE = "页面部件编码";
    public final static String ATTR_USAGE_SSI = "是否启用SSI";

    final static String ATTR_CODE = "code";

    final static String ATTR_SSI = "ssi";

    private final CmsSiteService siteService;

    private final CmsTemplateService templateService;

    private final CmsPageWidgetService pageWidgetService;


    @Override
    public String getTagName() {
        return TAG_NAME;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESC;
    }

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(ATTR_CODE, true, TagAttrDataType.STRING, ATTR_USAGE_CODE));
        tagAttrs.add(new TagAttr(ATTR_SSI, false, TagAttrDataType.BOOLEAN, ATTR_USAGE_SSI, Boolean.TRUE.toString()));
        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws Exception {
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);

        String code = attrs.get(ATTR_CODE);

        long siteId = TemplateUtils.evalSiteId(env);
        CmsPageWidgetDO pw = this.pageWidgetService.getOne(new CmsPageWidgetPageReqVO().setSiteId(siteId).setCode(code));
        Assert.notNull(pw, () -> new TemplateException(StrUtils.messageFormat("Page widget [code={0}] not found", code), env));
        if (!PageWidgetStatus.PUBLISHED.equals(pw.getStatus().toString())) {
            return null;
        }
        CmsSiteDO site = this.siteService.getSite(siteId);
        File templateFile = this.templateService.findTemplateFile(site, pw.getTemplate(), context.getPublishPipeCode());
        if(!templateFile.exists()){
            throw exception(INCLUDE_TEMPLATE_NOT_FOUND, pw.getTemplate());
        }
        boolean ssi = MapUtils.getBoolean(attrs, ATTR_SSI, EnableSSIProperty.getValue(site.getConfigProps()));
        String templateKey = SiteUtils.getTemplateKey(site.getPath(), pw.getPublishPipeCode(), pw.getTemplate());
        if (context.isPreview()) {
            env.getOut().write(this.processTemplate(env, pw, templateKey));
        } else {
            String siteRoot = SiteUtils.getSiteRoot(site, context.getPublishPipeCode());
            String staticFileName = PageWidgetUtils.getStaticFileName(pw, site.getStaticSuffix(pw.getPublishPipeCode()));
            String staticFilePath = pw.getPath() + staticFileName;
            if (ssi) {
                // 读取页面部件静态化内容
                String staticContent = templateService.getTemplateStaticContentCache(templateKey);
                if (Objects.isNull(staticContent) || !new File(siteRoot + staticFilePath).exists()) {
                    staticContent = this.processTemplate(env, pw, templateKey);
                    FileUtils.writeStringToFile(new File(siteRoot + staticFilePath), staticContent, StandardCharsets.UTF_8);
                    this.templateService.setTemplateStaticContentCache(templateKey, staticContent);
                }
                env.getOut().write(StrUtils.messageFormat(CmsIncludeTag.SSI_INCLUDE_TAG, "/" + staticFilePath));
            } else {
                // 非ssi模式无法使用缓存
                String staticContent = this.processTemplate(env, pw, templateKey);
                env.getOut().write(staticContent);
            }
        }
        return null;
    }

    private String processTemplate(Environment env, CmsPageWidgetDO pageWidget, String templateName)
            throws TemplateException, IOException {
        Writer out = env.getOut();
        try (StringWriter writer = new StringWriter()) {
            env.setOut(writer);
            Template includeTemplate = env.getTemplateForInclusion(templateName,
                    StandardCharsets.UTF_8.displayName(), true);
            env.setVariable(TemplateUtils.TemplateVariable_PageWidget, wrap(env, pageWidget));
            env.include(includeTemplate);
            return writer.getBuffer().toString();
        } finally {
            env.setOut(out);
        }
    }
}