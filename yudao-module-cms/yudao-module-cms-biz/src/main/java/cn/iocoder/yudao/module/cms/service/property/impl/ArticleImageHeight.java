package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 文章正文图片高度，默认：600
 * @date 2025/3/1 20:03
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + ArticleImageHeight.ID)
public class ArticleImageHeight implements CmsPropertyService {
    public final static String ID = "ArticleImageHeight";

    static UseType[] UseTypes = new UseType[] { UseType.Site, UseType.Catalog };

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
        return "文章正文图片高度";
    }

    @Override
    public boolean validate(String value) {
        return Objects.nonNull(value) && NumberUtils.isDigits(value);
    }

    @Override
    public Integer defaultValue() {
        return 600;
    }

    @Override
    public Integer getPropValue(Map<String, String> configProps) {
        return MapUtils.getInteger(configProps, getId(), defaultValue());
    }

    public static int getValue(Map<String, String> firstProps, Map<String, String> secondProps) {
        int value = ConfigPropertyUtils.getIntValue(ID, firstProps, secondProps);
        return value <= 0 ? 600 : value;
    }

}
