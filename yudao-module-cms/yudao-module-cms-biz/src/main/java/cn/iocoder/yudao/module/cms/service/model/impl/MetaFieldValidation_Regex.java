package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaFieldValidation;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * @author Lilia
 * @Description 正则表达式校验
 * @date 2025/3/25 05:29
 **/
@Component(IMetaFieldValidation.BEAN_PREFIX + MetaFieldValidation_Regex.TYPE)
public class MetaFieldValidation_Regex implements IMetaFieldValidation {

    static final String TYPE = "Regex";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public boolean validate(Object fieldValue, Map<String, Object> args) {
        if (ObjectUtils.isNullOrEmptyStr(fieldValue)) {
            return true;
        }
        String regex = MapUtils.getString(args, "regex");
        if (StringUtils.isEmpty(regex)) {
            return true;
        }
        return Pattern.matches(regex, fieldValue.toString());
    }
}
