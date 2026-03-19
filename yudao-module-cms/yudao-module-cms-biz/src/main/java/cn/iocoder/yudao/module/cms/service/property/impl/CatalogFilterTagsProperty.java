package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 用于生成静态页面的标签列表
 * @date 2025/6/24 22:30
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + CatalogFilterTagsProperty.ID)
public class CatalogFilterTagsProperty implements CmsPropertyService {

    public final static String ID = "FilterTags";

    static UseType[] UseTypes = new UseType[] { UseType.Site, UseType.Catalog };

    private static final String[] DEFAULT_VALUE = {};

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
        return "需要静态化的标签";
    }

    @Override
    public String[] defaultValue() {
        return DEFAULT_VALUE;
    }

    @Override
    public String[] getPropValue(Map<String, String> configProps) {
        String string = MapUtils.getString(configProps, getId());
        if (StringUtils.isNotEmpty(string)) {
            return JsonUtils.parseObject(string, String[].class);
        }
        return defaultValue();
    }

    public static String[] getContentTypesCodes(Map<String, String> firstProps, Map<String, String> secondProps) {
        String propValue = ConfigPropertyUtils.getStringValue(ID, firstProps, secondProps);
        if (StringUtils.isNotEmpty(propValue)) {
            return JsonUtils.parseObject(propValue, String[].class);
        }
        return DEFAULT_VALUE;
    }

    public static String[] getValue(Map<String, String> configProps) {
        String string = MapUtils.getString(configProps, ID);
        if (StringUtils.isNotEmpty(string)) {
            return JsonUtils.parseObject(string, String[].class);
        }
        return new String[0];
    }
}