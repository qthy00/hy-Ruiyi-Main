package cn.iocoder.yudao.module.cms.enums;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.impl.SiteApiUrlProperty;
import cn.iocoder.yudao.module.cms.utils.ReflectASMUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description 自定义表单常量
 * @date 2025/3/16 07:03
 **/
public class CustomFormConsts {

    public static final String STATICIZE_DIRECTORY = "include/customform/";

    public static final String TemplateVariable_CustomForm = "CustomForm";

    /**
     * uuid请求参数/header参数
     */
    public static final String PARAMETER_UUID = "_cc_uuid";

    public static String getCustomFormActionUrl(CmsSiteDO site, String publishPipeCode) {
        return SiteApiUrlProperty.getValue(site, publishPipeCode) + "api/customform/submit";
    }

    public static Map<String, Object> getCustomFormVariables(CmsCustomFormDO form, CmsSiteDO site, String publishPipeCode) {
        Map<String, Object> map = ReflectASMUtils.beanToMap(form);
        map.put("action", getCustomFormActionUrl(site, publishPipeCode));
        return map;
    }

    /**
     * 尝试获取uuid
     * 已登录用户取登录用户ID
     * 未登录用户尝试从请求参数/header参数/cookie参数获取
     */
    public static String tryToGetUUID(HttpServletRequest request) {
        Long userId = getLoginUserId();
        if (IdUtils.validate(userId)) {
            return userId.toString();
        }
        String uuid = request.getParameter("uuid"); // 兼容老版本
        if (StringUtils.isEmpty(uuid)) {
            uuid = request.getParameter(PARAMETER_UUID);
            if (StringUtils.isEmpty(uuid)) {
                uuid = request.getHeader(PARAMETER_UUID);
                if (StringUtils.isEmpty(uuid)) {
                    ServletUtils.getCookie(PARAMETER_UUID);
                }
            }
        }
        return uuid;
    }
}
