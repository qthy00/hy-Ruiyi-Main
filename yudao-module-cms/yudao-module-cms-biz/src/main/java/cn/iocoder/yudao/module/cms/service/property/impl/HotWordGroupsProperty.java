package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.util.Map;

/**
 * @author Lilia
 * @Description 热词分组
 * @date 2025/3/1 20:26
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + HotWordGroupsProperty.ID)
public class HotWordGroupsProperty implements CmsPropertyService {

    public final static String ID = "HotWordGroups";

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
        return "热词分组";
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

    public static String[] getHotWordGroupCodes(Map<String, String> firstProps, Map<String, String> secondProps) {
        String propValue = ConfigPropertyUtils.getStringValue(ID, firstProps, secondProps);
        if (StringUtils.isNotEmpty(propValue)) {
            return JsonUtils.parseObject(propValue, String[].class);
        }
        return DEFAULT_VALUE;
    }
}