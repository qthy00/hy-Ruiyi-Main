package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 百度收录API秘钥
 * @date 2025/3/1 20:08
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + BaiduPushAccessSecretProperty.ID)
public class BaiduPushAccessSecretProperty implements CmsPropertyService {
    public final static String ID = "BaiduPushAccessSecret";

    private final static String DEFAULT_VALUE = StringUtils.EMPTY;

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
        return "百度收录API秘钥";
    }

    @Override
    public String defaultValue() {
        return DEFAULT_VALUE;
    }

    public static String getValue(Map<String, String> configProps) {
        String value = ConfigPropertyUtils.getStringValue(ID, configProps);
        if (StringUtils.isEmpty(value)) {
            value = DEFAULT_VALUE;
        }
        return value;
    }
}
