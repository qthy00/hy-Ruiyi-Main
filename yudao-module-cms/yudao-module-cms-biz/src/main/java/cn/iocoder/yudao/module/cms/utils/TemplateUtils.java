package cn.iocoder.yudao.module.cms.utils;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.security.config.SecurityProperties;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.fixed.config.TemplateSuffix;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.CmsCoreConstants;
import cn.iocoder.yudao.module.cms.service.property.impl.SiteApiUrlProperty;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import freemarker.core.Environment;
import freemarker.template.TemplateHashModel;
import freemarker.template.TemplateModel;
import freemarker.template.TemplateModelException;
import freemarker.template.TemplateNumberModel;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 22:36
 **/
@Component
@RequiredArgsConstructor
public class TemplateUtils {

    /**
     * 模板变量：请求参数
     */
   public static final String TemplateVariable_Request = "Request";

    /**
     * 模板变量：<@cms_include>标签file属性请求参数
     */
    public static final String TemplateVariable_IncludeRequest = "IncludeRequest";

    /**
     * 模板变量：预览模式登录用户token键名
     */
    public static final String TemplateVariable_TokenName = "TokenName";

    /**
     * 模板变量：预览模式登录用户token
     */
    public static final String TemplateVariable_Token = "Token";

    /**
     * 模板变量：是否预览模式
     */
    public static final String TemplateVariable_IsPreview = "IsPreview";

    /**
     * 模板变量：发布通道编码
     */
    public static final String TemplateVariable_PublishPipeCode = "PublishPipeCode";

    /**
     * 模板变量：发布通道静态化文件访问前缀
     */
    public static final String TemplateVariable_Prefix = "Prefix";

    /**
     * 模板变量：资源文件访问前缀
     */
    public static final String TemplateVariable_ResourcePrefix = "ResourcePrefix";

    /**
     * 模板变量：站点API访问前缀
     */
    public static final String TemplateVariable_ApiPrefix = "ApiPrefix";

    /**
     * 模板变量：站点信息
     */
    public static final String TemplateVariable_Site = "Site";

    /**
     * 模板变量：栏目信息
     */
    public static final String TemplateVariable_Catalog = "Catalog";

    /**
     * 模板变量：内容信息
     */
    public static final String TemplateVariable_Content = "Content";

    /**
     * 模板变量：内容类型
     */
    public static final String TemplateVariable_ContentType = "ContentType";
    /**
     * 模板变量：当前标签名
     */
    public static final String TemplateVariable_Tag = "Tag";

    /**
     * 模板变量：页面组件信息
     */
    public static final String TemplateVariable_PageWidget = "PageWidget";

    /**
     * 模板变量：logo链接
     */
    public static final String TemplateVariable_OBJ_LogoSrc = "logoSrc";

    /**
     * 模板变量：访问地址
     */
    public static final String TemplateVariable_OBJ_Link = "link";

    /**
     * 模板变量：站点域名
     */
    public static final String TemplateVariable_Domain = "domain";

    /**
     * 模板变量：客户端类型，适用动态模板访问
     */
    public final static String TemplateVariable_ClientType = "ClientType";


    private static final SecurityProperties securityProperties = SpringUtils.getBean(SecurityProperties.class);





    public static String evalPrefix(Environment env) throws TemplateModelException {
        return FreeMarkerUtils.evalStringVariable(env, TemplateVariable_Prefix);
    }

    public static String evalApiPrefix(Environment env) throws TemplateModelException {
        return FreeMarkerUtils.evalStringVariable(env, TemplateVariable_ApiPrefix);
    }

    public static Long evalSiteId(Environment env) throws TemplateModelException {
        return FreeMarkerUtils.evalLongVariable(env, "Site.id");
    }

    public static Long evalCatalogId(Environment env) throws TemplateModelException {
        return FreeMarkerUtils.evalLongVariable(env, "Catalog.id");
    }

    public static Long evalContentId(Environment env) throws TemplateModelException {
        return FreeMarkerUtils.evalLongVariable(env, "Content.id");
    }

    public static Long findCatalogId(Environment env) {
        try {
            TemplateModel model = env.getVariable("Catalog");
            if (!(model instanceof TemplateHashModel)) {
                return null;
            }
            model = ((TemplateHashModel) model).get("catalogId");
            if (model instanceof TemplateNumberModel m) {
                return m.getAsNumber().longValue();
            }
        } catch (TemplateModelException e) {
            // ignore
        }
        return null;
    }

    public static Long findContentId(Environment env) {
        try {
            TemplateModel model = env.getVariable("Content");
            if (!(model instanceof TemplateHashModel)) {
                return null;
            }
            model = ((TemplateHashModel) model).get("contentId");
            if (model instanceof TemplateNumberModel m) {
                return m.getAsNumber().longValue();
            }
        } catch (TemplateModelException e) {
            // ignore
        }
        return null;
    }


    /**
     * 添加站点数据到模板上线文变量中
     *
     * @param site 站点
     * @param context 模板上下文
     */
    public static void addSiteVariables(CmsSiteDO site, TemplateContext context) {
        // 站点属性
        Map<String, Object> mapSite = ReflectASMUtils.beanToMap(site);
        // 扩展属性
        Map<String, Object> configProps = ConfigPropertyUtils.parseConfigProps(site.getConfigProps(), CmsPropertyService.UseType.Site);
        configProps.forEach((key, value) -> mapSite.put(CmsCoreConstants.CONFIG_PROP_FIELD_PREFIX + key, value));
        // 站点logo
        String siteLogo = InternalUrlUtils.getActualUrl(site.getLogo(), context.getPublishPipeCode(), context.isPreview());
        if (StringUtils.isNotEmpty(siteLogo)) {
            mapSite.put(TemplateVariable_OBJ_LogoSrc, siteLogo);
        }
        // 站点链接
        String siteLink = SiteUtils.getSiteLink(site, context.getPublishPipeCode(), context.isPreview());
        mapSite.put(TemplateVariable_OBJ_Link, siteLink);
        context.getVariables().put(TemplateVariable_Site, mapSite);
    }

    /**
     * 添加栏目数据到模板上下文变量中
     *
     * @param site 站点
     * @param catalog 栏目
     * @param context 模板上下文
     */
    public static void addCatalogVariables(CmsSiteDO site, CmsColumnDO catalog, TemplateContext context) {
        Map<String, Object> mapCatalog = ReflectASMUtils.beanToMap(catalog);
        // 扩展属性
        Map<String, Object> configProps = ConfigPropertyUtils.parseConfigProps(catalog.getConfigProps(), CmsPropertyService.UseType.Catalog);
        configProps.forEach((key, value) -> mapCatalog.put(CmsCoreConstants.CONFIG_PROP_FIELD_PREFIX + key, value));
        // 栏目logo
        String catalogLogo = InternalUrlUtils.getActualUrl(catalog.getLogo(), context.getPublishPipeCode(), context.isPreview());
        if (StringUtils.isNotEmpty(catalogLogo)) {
            mapCatalog.put(TemplateVariable_OBJ_LogoSrc, catalogLogo);
        }
        // 栏目链接
        String catalogLink = CatalogUtils.getCatalogLink(site, catalog, 1, context.getPublishPipeCode(), context.isPreview());
        mapCatalog.put(TemplateVariable_OBJ_Link, catalogLink);
        String catalogListLink = CatalogUtils.getCatalogListLink(site, catalog, 1, context.getPublishPipeCode(), null, null, context.isPreview());
        mapCatalog.put("listLink", catalogListLink);
        context.getVariables().put(TemplateVariable_Catalog, mapCatalog);
    }

    /**
     * 创建模板初始变量，包括全局变量和站点信息
     *
     * @param site 站点
     * @param context 模板上下文
     */
    public static void initGlobalVariables(CmsSiteDO site, TemplateContext context) {
        context.getVariables().put(TemplateVariable_IsPreview, context.isPreview());
        context.getVariables().put(TemplateVariable_PublishPipeCode, context.getPublishPipeCode());
        // 发布通道静态化文件访问前缀
        String prefix = SiteUtils.getPublishPipePrefix(site, context.getPublishPipeCode(), context.isPreview());
        context.getVariables().put(TemplateVariable_Prefix, prefix);
        // 资源文件访问前缀
        String resourcePrefix = SiteUtils.getResourcePrefix(site, context.getPublishPipeCode(), context.isPreview());
        context.getVariables().put(TemplateVariable_ResourcePrefix, resourcePrefix);
        // 站点API访问前缀
        context.getVariables().put(TemplateVariable_ApiPrefix, SiteApiUrlProperty.getValue(site, context.getPublishPipeCode()));
        // 站点域名
        context.getVariables().put(TemplateVariable_Domain, site.getUrl(context.getPublishPipeCode()));
        // 添加站点数据
        addSiteVariables(site, context);
    }

    public static String appendTokenParameter(String url, Environment env) throws Exception {
        if (StringUtils.isEmpty(url)) {
            return url;
        }
        String tokenName = FreeMarkerUtils.getStringVariable(env, TemplateVariable_TokenName);
        String token = FreeMarkerUtils.getStringVariable(env, TemplateVariable_Token);
        if(StringUtils.isEmpty(token) || StringUtils.isEmpty(tokenName)){
            return url;
        }
        if (url.contains("?")) {
            return url + "&" + tokenName + "=" + token;
        }
        return url + "?" + token + "=" + token;
    }

    public static String appendTokenParameter(String url) {
        if (StringUtils.isEmpty(url)) {
            return url;
        }
        String tokenName = securityProperties.getTokenHeader();
        String tokenParameter = securityProperties.getTokenParameter();

        String token = ServletUtils.getHeader(Objects.requireNonNull(ServletUtils.getRequest()), tokenName);
        if (StrUtil.isEmpty(token)) {
           token = ServletUtils.getParameters().get(tokenParameter);
        }
        if (StrUtil.isEmpty(token)) {
            Map<String, String> paramMap = ServletUtils.getParamMap(ServletUtils.getRequest());
            token = paramMap.get(tokenName);
        }

        if (url.contains("?")) {
            return url + "&" + tokenName + "=" + token;
        }
        return url + "?" + tokenName + "=" + token;
    }


    /**
     * 页面区块静态文件相对路径
     *
     * @param site 站点
     * @param publishPipeCode 发布通道编码
     * @param includeTemplateName 相对resourceRoot的模板路径
     */
    public static String getIncludeRelativeStaticPath(CmsSiteDO site, String publishPipeCode, String includeTemplateName) {
        String siteTemplatePath = SiteUtils.getSiteTemplatePath(site.getPath(), publishPipeCode);
        return "include/" + includeTemplateName.substring(siteTemplatePath.length(),
                includeTemplateName.length() - TemplateSuffix.getValue().length())
                + "." + site.getStaticSuffix(publishPipeCode);
    }






}
