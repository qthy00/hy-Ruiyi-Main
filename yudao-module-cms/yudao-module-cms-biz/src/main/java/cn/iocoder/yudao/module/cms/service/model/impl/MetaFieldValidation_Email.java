package cn.iocoder.yudao.module.cms.service.model.impl;


import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaFieldValidation;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;


/**
 * @author Lilia
 * @Description Email
 * @date 2025/3/25 05:27
 **/
@Component(IMetaFieldValidation.BEAN_PREFIX + MetaFieldValidation_Email.TYPE)
public class MetaFieldValidation_Email implements IMetaFieldValidation {

    static final String EmailPattern = "^[\\w-]+(\\.[\\w-]+)*@[\\w-]+(\\.[\\w-]+)*(\\.[a-zA-Z]{2,})$";

    static final String TYPE = "Email";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public boolean validate(Object fieldValue, Map<String, Object> args) {
        if (ObjectUtils.isNullOrEmptyStr(fieldValue)) {
            return true;
        }
        return Pattern.matches(EmailPattern, fieldValue.toString());
    }
}
