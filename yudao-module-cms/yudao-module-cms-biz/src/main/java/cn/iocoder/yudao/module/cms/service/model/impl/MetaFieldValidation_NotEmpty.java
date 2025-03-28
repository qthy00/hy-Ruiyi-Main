package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaFieldValidation;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 非空判断
 * @date 2025/3/25 05:28
 **/
@Component(IMetaFieldValidation.BEAN_PREFIX + MetaFieldValidation_NotEmpty.TYPE)
public class MetaFieldValidation_NotEmpty implements IMetaFieldValidation {

    static final String TYPE = "NotEmpty";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public boolean validate(Object fieldValue, Map<String, Object> args) {
        if (Objects.isNull(fieldValue)) {
            return false;
        }
        if (fieldValue.getClass().isArray()) {
            Object[] arr = (Object[]) fieldValue;
            return arr.length > 0;
        } else if (fieldValue instanceof Collection<?> list) {
            return !list.isEmpty();
        }
        return  StrUtils.isNotEmpty(fieldValue.toString());
    }
}
