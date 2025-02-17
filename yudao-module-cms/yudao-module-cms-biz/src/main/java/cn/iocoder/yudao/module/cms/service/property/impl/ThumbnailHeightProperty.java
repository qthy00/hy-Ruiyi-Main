package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 19:24
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + ThumbnailHeightProperty.ID)
public class ThumbnailHeightProperty implements CmsPropertyService {
    public final static String ID = "ThumbnailHeight";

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
        return "素材库图片默认缩略图高度配置";
    }

    @Override
    public boolean validate(String value) {
        return StrUtil.isEmpty(value) || NumberUtils.isCreatable(value);
    }

    @Override
    public Integer defaultValue() {
        return 128;
    }

    @Override
    public Integer getPropValue(Map<String, String> configProps) {
        String string = MapUtils.getString(configProps, getId());
        if (this.validate(string)) {
            return NumberUtils.toInt(string);
        }
        return defaultValue();
    }

    public static int getValue(Map<String, String> siteProps) {
        return ConfigPropertyUtils.getIntValue(ID, siteProps);
    }
}