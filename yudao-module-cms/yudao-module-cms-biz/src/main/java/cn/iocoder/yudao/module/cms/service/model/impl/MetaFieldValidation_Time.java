package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaFieldValidation;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * @author Lilia
 * @Description 时间格式：HH:mm:ss
 * @date 2025/3/25 05:29
 **/
@Component(IMetaFieldValidation.BEAN_PREFIX + MetaFieldValidation_Time.TYPE)
public class MetaFieldValidation_Time implements IMetaFieldValidation {

    static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    static final String TYPE = "Time";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public boolean validate(Object fieldValue, Map<String, Object> args) {
        if (ObjectUtils.isNullOrEmptyStr(fieldValue)) {
            return true;
        }
        try {
            LocalTime.parse(fieldValue.toString(), FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
