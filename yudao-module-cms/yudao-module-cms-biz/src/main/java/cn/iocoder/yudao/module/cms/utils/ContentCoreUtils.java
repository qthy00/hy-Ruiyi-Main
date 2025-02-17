package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;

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
    private static final Map<String, CmsResourceType> ResourceTypes = SpringUtils.getBeanMap(CmsResourceType.class);


    public static List<CmsResourceType> getResourceTypes() {
        return ResourceTypes.values().stream().toList();
    }
}
