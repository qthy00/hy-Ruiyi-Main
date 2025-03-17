package cn.iocoder.yudao.module.cms.enums;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.impl.SiteApiUrlProperty;
import cn.iocoder.yudao.module.cms.utils.ReflectASMUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.customform.CmsCustomFormDO;

import java.util.Map;

/**
 * @author Lilia
 * @Description 自定义表单常量
 * @date 2025/3/16 07:03
 **/
public class CustomFormConsts {

    public static final String STATICIZE_DIRECTORY = "include/customform/";

    public static final String TemplateVariable_CustomForm = "CustomForm";

    public static String getCustomFormActionUrl(CmsSiteDO site, String publishPipeCode) {
        return SiteApiUrlProperty.getValue(site, publishPipeCode) + "api/customform/submit";
    }

    public static Map<String, Object> getCustomFormVariables(CmsCustomFormDO form, CmsSiteDO site, String publishPipeCode) {
        Map<String, Object> map = ReflectASMUtils.beanToMap(form);
        map.put("action", getCustomFormActionUrl(site, publishPipeCode));
        return map;
    }
}
