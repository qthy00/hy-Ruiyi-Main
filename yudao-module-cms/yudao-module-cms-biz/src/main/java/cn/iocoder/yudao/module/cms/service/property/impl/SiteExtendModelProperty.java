package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 站点扩展模型
 * @date 2025/2/25 13:09
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + SiteExtendModelProperty.ID)
public class SiteExtendModelProperty implements CmsPropertyService {
    public final static String ID = "SiteExtendModel";

    static UseType[] UseTypes = new UseType[] { UseType.Site };

    @Override
    public UseType[] getUseTypes() {
        return UseTypes;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "站点扩展模型";
    }

    public static String getValue(Map<String, String> siteConfigProps) {
        return ConfigPropertyUtils.getStringValue(ID, siteConfigProps, null);
    }
}
