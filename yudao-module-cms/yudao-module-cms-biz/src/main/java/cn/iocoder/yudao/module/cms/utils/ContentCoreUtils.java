package cn.iocoder.yudao.module.cms.utils;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 14:18
 **/
public class ContentCoreUtils {


    /**
     * 资源类型
     */
    private static final Map<String, CmsResourceType> ResourceTypes = SpringUtil.getBeanMap(CmsResourceType.class);

    /**
     * 内部内容类型
     */
    private static final Map<String, IInternalDataType> InternalDataTypes = SpringUtil.getBeanMap(IInternalDataType.class);
    /**
     * 动态模板类型
     */
    private static final Map<String, CmsDynamicPageTypeService> DynamicPageTypes = SpringUtil.getBeanMap(CmsDynamicPageTypeService.class);


    public static List<CmsResourceType> getResourceTypes() {
        System.out.println(ResourceTypes);
        return ResourceTypes.values().stream().toList();
    }

    public static IInternalDataType getInternalDataType(String typeId) {
        IInternalDataType idt = InternalDataTypes.get(IInternalDataType.BEAN_NAME_PREFIX + typeId);
        Assert.notNull(idt, "不支持的内部数据类型：{}", idt);
        return idt;
    }

    public static Collection<CmsDynamicPageTypeService> getDynamicPageTypes() {
        return DynamicPageTypes.values();
    }
}
