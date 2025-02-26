package cn.iocoder.yudao.module.cms.utils;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import cn.iocoder.yudao.module.cms.service.column.ICatalogType;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import cn.iocoder.yudao.module.cms.template.ITemplateType;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 14:18
 **/
public class ContentCoreUtils {

    /**
     * 栏目类型
     */
    private static final Map<String, ICatalogType> CatalogTypes = SpringUtil.getBeanMap(ICatalogType.class);


    /**
     * 内容类型
     */
    private static final Map<String, IContentType> ContentTypes = SpringUtil.getBeanMap(IContentType.class);

    /**
     * 内部内容类型
     */
    private static final Map<String, IInternalDataType> InternalDataTypes = SpringUtil.getBeanMap(IInternalDataType.class);

    /**
     * 资源类型
     */
    private static final Map<String, CmsResourceType> ResourceTypes = SpringUtil.getBeanMap(CmsResourceType.class);


    /**
     * 模板类型
     */
    private static final Map<String, ITemplateType> TemplateTypes = SpringUtil.getBeanMap(ITemplateType.class);

    /**
     * 动态模板类型
     */
    private static final Map<String, CmsDynamicPageTypeService> DynamicPageTypes = SpringUtil.getBeanMap(CmsDynamicPageTypeService.class);

    /**
     * 页面组件类型
     */
    private static final Map<String, IPageWidgetType> PageWidgetTypes = SpringUtil.getBeanMap(IPageWidgetType.class);


    /**
     * 内容路径规则类型
     */
    private static final Map<String, IContentPathRule> ContentPathRules = SpringUtil.getBeanMap(IContentPathRule.class);



    public static IContentPathRule getContentPathRule(String typeId) {
        return ContentPathRules.get(IContentPathRule.BEAN_PREFIX + typeId);
    }

    public static Collection<IContentPathRule> getContentPathRules() {
        return ContentPathRules.values();
    }

    public static CmsResourceType getResourceType(String typeId) {
        CmsResourceType rt = ResourceTypes.get(CmsResourceType.BEAN_NAME_PREFIX + typeId);
        if(rt == null){
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, typeId);
        }
        return rt;
    }

    public static List<CmsResourceType> getResourceTypes() {
        System.out.println(ResourceTypes);
        return ResourceTypes.values().stream().toList();
    }

    public static IInternalDataType getInternalDataType(String typeId) {
        IInternalDataType idt = InternalDataTypes.get(IInternalDataType.BEAN_NAME_PREFIX + typeId);
        if(idt == null){
            throw exception(CMS_INTERNAL_UNSUPPORTED_TYPE, typeId);
        }
        return idt;
    }

    public static IContentType getContentType(String contentTypeId) {
        IContentType ct = ContentTypes.get(IContentType.BEAN_NAME_PREFIX + contentTypeId);
        if(ct == null){
            throw exception(UNSUPPORTED_CONTENT_TYPE, contentTypeId);
        }
        return ct;
    }

    public static Map<String, IContentType> getContentTypeMap() {
        return ContentTypes;
    }


    public static Collection<CmsDynamicPageTypeService> getDynamicPageTypes() {
        return DynamicPageTypes.values();
    }
}
