package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 敏感词开关
 * @date 2025/3/1 20:29
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + SensitiveWordEnableProperty.ID)
public class SensitiveWordEnableProperty implements CmsPropertyService {
    public final static String ID = "SensitiveWordEnable";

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
        return "是否开启文章保存敏感词替换";
    }

    @Override
    public Boolean defaultValue() {
        return YesOrNo.NO;
    }

    public static Boolean getValue(Map<String, String> firstConfigProps, Map<String, String> secondConfigProps) {
        String v = ConfigPropertyUtils.getStringValue(ID, firstConfigProps, secondConfigProps);
        boolean value = YesOrNo.isYes(Boolean.valueOf(v));
        if (StringUtils.isEmpty(v)) {
            value = true;
        }
        return value;
    }
}
