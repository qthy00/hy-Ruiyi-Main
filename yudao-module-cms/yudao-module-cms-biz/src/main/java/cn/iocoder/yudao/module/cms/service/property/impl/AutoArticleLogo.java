package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 自动提取文章正文首图作为Logo
 * @date 2025/3/1 20:05
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + AutoArticleLogo.ID)
public class AutoArticleLogo implements CmsPropertyService {
    public final static String ID = "AutoArticleLogo";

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
        return "自动提取文章正文首图作为Logo";
    }

    @Override
    public Boolean defaultValue() {
        return YesOrNo.NO;
    }

    public static boolean getValue(Map<String, String> props) {
        String value = ConfigPropertyUtils.getStringValue(ID, props);
        return YesOrNo.isYes(Boolean.valueOf(value));
    }
}
