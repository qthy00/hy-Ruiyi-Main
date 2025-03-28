package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaFieldValidation;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description 数字校验
 * @date 2025/3/25 05:28
 **/
@Component(IMetaFieldValidation.BEAN_PREFIX + MetaFieldValidation_Number.TYPE)
public class MetaFieldValidation_Number implements IMetaFieldValidation {

    static final String TYPE = "Number";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public boolean validate(Object fieldValue, Map<String, Object> args) {
        return ObjectUtils.isNullOrEmptyStr(fieldValue) || NumberUtils.isCreatable(fieldValue.toString());
    }
}
