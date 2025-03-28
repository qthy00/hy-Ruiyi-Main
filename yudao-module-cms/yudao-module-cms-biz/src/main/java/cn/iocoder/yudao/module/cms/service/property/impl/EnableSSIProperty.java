package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 是否支持SSI
 * @date 2025/3/1 20:23
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + EnableSSIProperty.ID)
public class EnableSSIProperty implements CmsPropertyService {

    public final static String ID = "SSIEnabled";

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
        return "是否支持SSI";
    }

    @Override
    public Boolean defaultValue() {
        return YesOrNo.YES;
    }

    public static boolean getValue(Map<String, String> props) {
        String v = ConfigPropertyUtils.getStringValue(ID, props);
        boolean value = YesOrNo.isYes(Boolean.valueOf(v));
        if (StringUtils.isEmpty(v)) {
            value = true;
        }
        return value;
    }
}

