package cn.iocoder.yudao.module.cms.template.impl.tag;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableSSIProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;

import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.enums.TagAttrDataType;
import cn.iocoder.yudao.module.staticize.tag.AbstractTag;
import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import freemarker.core.Environment;
import freemarker.template.*;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.MISSION_TAG_ATTRIBUTE;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 19:55
 **/
@Slf4j
@RequiredArgsConstructor
@Component
public class CmsIncludeTag extends AbstractTag {

    public static final String TAG_NAME = "cms_include";
    public final static String NAME = "模板引用标签";
    public final static String DESC = "引用其他模板内容，支持ssi引用标签";
    public final static String ATTR_USAGE_FILE = "引用模板文件路径（相对模板目录template/）";
    public final static String ATTR_USAGE_SSI = "是否启用SSI";
    public final static String ATTR_USAGE_VIRTUAL = "是否启用virtual模式，此模式下区块无法继承当前页面上的变量，需要通过参数传入需要的变量";
    public final static String ATTR_USAGE_CACHE = "是否启用缓存";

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

    private static final String ATTR_FILE = "file";

    private static final String ATTR_SSI = "ssi";

    private static final String ATTR_VIRTUAL = "virtual";

    private static final String ATTR_CACHE = "cache";

    /**
     * <@cms_include file="footer.template.html"></@cms_include>
     */
    public static final String SSI_INCLUDE_TAG = "<!--#include file=\"{0}\" -->\n";

    /**
     * 使用virtual来访问动态区块内容，实际访问后台/ssi/virtual接口返回html内容后包含在前端页面中。
     * 与ajax异步获取内容不同，此方式可将动态内容与html同步返回有利于Spider获取页面更新， 包含模板中可用${Request.xxx}获取参数值
     *
     * <@cms_include virtual="footer.template.html?t=123&c=ddd"></@cms_include>
     */
    public static final String SSI_INCLUDE_VIRTUAL_TAG = "<!--#include virtual=\"{0}\" -->\n";

    private final CmsSiteService siteService;

    private final CmsTemplateService templateService;

    @Override
    public List<TagAttr> getTagAttrs() {
        List<TagAttr> tagAttrs = new ArrayList<>();
        tagAttrs.add(new TagAttr(ATTR_FILE, true, TagAttrDataType.STRING, ATTR_USAGE_FILE));
        tagAttrs.add(new TagAttr(ATTR_SSI, false, TagAttrDataType.BOOLEAN, ATTR_USAGE_SSI, Boolean.TRUE.toString()));
        tagAttrs.add(new TagAttr(ATTR_VIRTUAL, false, TagAttrDataType.BOOLEAN, ATTR_USAGE_VIRTUAL, Boolean.FALSE.toString()));
        tagAttrs.add(new TagAttr(ATTR_CACHE, false, TagAttrDataType.BOOLEAN, ATTR_USAGE_CACHE, Boolean.TRUE.toString()));

        return tagAttrs;
    }

    @Override
    public Map<String, TemplateModel> execute0(Environment env, Map<String, String> attrs)
            throws Exception {
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);

        String file = attrs.get(ATTR_FILE);
        if(StringUtils.isEmpty(file)){
            throw exception(MISSION_TAG_ATTRIBUTE, TAG_NAME, ATTR_FILE);
        }

        Long siteId = TemplateUtils.evalSiteId(env);
        CmsSiteDO site = this.siteService.getSite(siteId);

        boolean ssi = MapUtils.getBoolean(attrs, ATTR_SSI, EnableSSIProperty.getValue(site.getConfigProps()));
        boolean virtual = Boolean.parseBoolean(attrs.get(ATTR_VIRTUAL));
        boolean cache = Boolean.parseBoolean(attrs.get(ATTR_CACHE));

        String templateFile = StringUtils.substringBefore(file, "?");
        String params = StringUtils.substringAfter(file, "?");

        String includeTemplateKey = SiteUtils.getTemplateKey(site.getPath(), context.getPublishPipeCode(), templateFile);
        if (context.isPreview()) {
            Template includeTemplate = env.getTemplateForInclusion(includeTemplateKey,
                    StandardCharsets.UTF_8.displayName(), true);
            Map<String, String> paramsMap = StrUtils.splitToMap(params, "&", "=");
            Map<String, String> mergeParams = mergeRequestVariable(env, paramsMap);
            env.setVariable(TemplateUtils.TemplateVariable_Request, wrap(env, mergeParams));
            // TODO 兼容历史版本，1.6.0移除IncludeRequest模板变量
            env.setVariable("IncludeRequest", wrap(env, mergeParams));
            env.include(includeTemplate);
        } else if (virtual) {
            // 动态模板
            String virtualPath = "/cms/ssi/virtual?sid=" + siteId + "&pp=" + context.getPublishPipeCode()
                    + "&t=" + templateFile + "&" + params;
            env.getOut().write(StrUtils.messageFormat(SSI_INCLUDE_VIRTUAL_TAG, virtualPath));
        } else {
            String cacheKey = includeTemplateKey + (StringUtils.isEmpty(params) ? "" : ("?" + params));
            String siteRoot = SiteUtils.getSiteRoot(site, context.getPublishPipeCode());
            String staticFilePath = TemplateUtils.getIncludeRelativeStaticPath(site,
                    context.getPublishPipeCode(), includeTemplateKey);
            String staticContent = cache ? templateService.getTemplateStaticContentCache(cacheKey) : null;
            if (Objects.isNull(staticContent) || !new File(siteRoot + staticFilePath).exists()) {
                staticContent = processTemplate(env, StrUtils.getPathParameterMap(file), includeTemplateKey);
                if (ssi) {
                    FileUtils.writeStringToFile(new File(siteRoot + staticFilePath), staticContent, StandardCharsets.UTF_8);
                }
                if (cache) {
                    this.templateService.setTemplateStaticContentCache(cacheKey, staticContent);
                }
            }
            if (ssi) {
                env.getOut().write(StrUtils.messageFormat(SSI_INCLUDE_TAG, "/" + staticFilePath));
            } else {
                env.getOut().write(staticContent);
            }
        }
        return null;
    }

    private Map<String, String> mergeRequestVariable(Environment env, Map<String, String> params) throws TemplateModelException {
        TemplateModel variable = env.getVariable(TemplateUtils.TemplateVariable_Request);
        if (Objects.nonNull(variable)) {
            if (variable instanceof TemplateHashModelEx2 req) {
                for (TemplateHashModelEx2.KeyValuePairIterator iterator = req.keyValuePairIterator();iterator.hasNext();) {
                    TemplateHashModelEx2.KeyValuePair next = iterator.next();
                    String key = ((SimpleScalar) next.getKey()).getAsString();
                    if (params.containsKey(key)) {
                        log.warn("<@cms_include> file parameter `{}` conflicts with the Request parameter.", key);
                    }
                    params.put(key, ((SimpleScalar) next.getValue()).getAsString());
                }
            }
        }
        return params;
    }

    /**
     * 生成包含模板静态化内容
     */
    private String processTemplate(Environment env, Map<String, String> params, String includeTemplateName)
            throws TemplateException, IOException {
        Writer out = env.getOut();
        try (StringWriter writer = new StringWriter()) {
            env.setOut(writer);
            Template includeTemplate = env.getTemplateForInclusion(includeTemplateName,
                    StandardCharsets.UTF_8.displayName(), true);
            Map<String, String> mergeParams = mergeRequestVariable(env, params);
            env.setVariable(TemplateUtils.TemplateVariable_Request, wrap(env, mergeParams));
            // TODO 兼容历史版本，1.6.0版本移除IncludeRequest模板变量
            env.setVariable("IncludeRequest", wrap(env, mergeParams));
            env.include(includeTemplate);
            return writer.getBuffer().toString();
        } finally {
            env.setOut(out);
        }
    }
}
