package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;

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

    public static String getUserId() {
        Long userId = WebFrameworkUtils.getLoginUserId();
        return userId != null ? userId.toString() : "";
    }
}
