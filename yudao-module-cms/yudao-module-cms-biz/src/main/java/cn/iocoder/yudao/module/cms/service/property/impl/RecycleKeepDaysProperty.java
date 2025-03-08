package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/1 20:28
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + RecycleKeepDaysProperty.ID)
public class RecycleKeepDaysProperty implements CmsPropertyService {

    public final static String ID = "RecycleKeepDays";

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
        return "回收站内容保留天数";
    }

    @Override
    public boolean validate(String value) {
        return StringUtils.isEmpty(value) || NumberUtils.isDigits(value);
    }

    @Override
    public Integer defaultValue() {
        return 30;
    }

    @Override
    public Integer getPropValue(Map<String, String> configProps) {
        String string = MapUtils.getString(configProps, getId());
        if (NumberUtils.isDigits(string)) {
            return NumberUtils.toInt(string);
        }
        return defaultValue();
    }

    public static int getValue(Map<String, String> props) {
        return ConfigPropertyUtils.getIntValue(ID, props);
    }
}
