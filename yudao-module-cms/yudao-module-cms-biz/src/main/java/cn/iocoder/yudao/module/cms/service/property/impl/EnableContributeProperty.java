package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 是否允许投稿
 * @date 2025/3/1 20:19
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + EnableContributeProperty.ID)
public class EnableContributeProperty implements CmsPropertyService {
    public final static String ID = "EnableContribute";

    static UseType[] UseTypes = new UseType[] { UseType.Catalog };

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
        return "是否允许投稿";
    }

    @Override
    public Boolean defaultValue() {
        return YesOrNo.NO;
    }

    public static boolean getValue(Map<String, String> configProps) {
        String value = ConfigPropertyUtils.getStringValue(ID, configProps);
        return YesOrNo.isYes(Boolean.valueOf(value));
    }
}
