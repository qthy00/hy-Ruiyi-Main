package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;

/**
 * @author Lilia
 * @Description  常用的工具方法
 * @date 2024-06-05 11:29
 **/
public class CmsCommonUtils {

    public static Long getTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        return tenantId != null ? tenantId : 0L;
    }
}
