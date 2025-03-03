package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 开启文章保存易错词替换
 * @date 2025/3/1 20:24
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + ErrorProneWordEnableProperty.ID)
public class ErrorProneWordEnableProperty implements CmsPropertyService {
    public final static String ID = "ErrorProneWordEnable";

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
        return "开启文章保存易错词替换";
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
