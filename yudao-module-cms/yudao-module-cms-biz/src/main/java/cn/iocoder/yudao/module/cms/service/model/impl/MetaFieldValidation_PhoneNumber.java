package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaFieldValidation;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * @author Lilia
 * @Description 手机号码校验
 * @date 2025/3/25 05:29
 **/
@Component(IMetaFieldValidation.BEAN_PREFIX + MetaFieldValidation_PhoneNumber.TYPE)
public class MetaFieldValidation_PhoneNumber implements IMetaFieldValidation {

    static final String PhoneNumberPattern = "^1[3-9]\\d{9}$";

    static final String TYPE = "PhoneNumber";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public boolean validate(Object fieldValue, Map<String, Object> args) {
        if (ObjectUtils.isNullOrEmptyStr(fieldValue)) {
            return true;
        }
        return Pattern.matches(PhoneNumberPattern, fieldValue.toString());
    }
}
