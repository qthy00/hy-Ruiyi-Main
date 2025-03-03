package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 百度统计ApiKey
 * @date 2025/3/1 20:09
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + BaiduTjApiKeyProperty.ID)
public class BaiduTjApiKeyProperty implements CmsPropertyService {
    public final static String ID = "BaiduTjApiKey";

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
        return "百度统计ApiKey";
    }

    @Override
    public boolean isSensitive() {
        return true;
    }

    public static String getValue(Map<String, String> siteConfigProps) {
        return ConfigPropertyUtils.getStringValue(ID, siteConfigProps);
    }
}
