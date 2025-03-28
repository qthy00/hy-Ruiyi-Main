package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 内容发布时更新内容列表页的最大页数
 * @date 2025/2/26 20:43
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + MaxPageOnContentPublishProperty.ID)
public class MaxPageOnContentPublishProperty implements CmsPropertyService {

    public final static String ID = "MaxPageOnContentPublish";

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
        return "内容发布更新列表页数";
    }

    @Override
    public boolean validate(String value) {
        return StrUtils.isEmpty(value) || NumberUtils.isCreatable(value);
    }

    @Override
    public Integer defaultValue() {
        return 0;
    }

    @Override
    public Integer getPropValue(Map<String, String> configProps) {
        String string = MapUtils.getString(configProps, getId());
        if (NumberUtils.isCreatable(string)) {
            return NumberUtils.toInt(string);
        }
        return defaultValue();
    }

    public static int getValue(Map<String, String> props) {
        return ConfigPropertyUtils.getIntValue(ID, props);
    }
}
