package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaFieldValidation;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;


/**
 * @author Lilia
 * @Description 日期格式：yyyy-MM-dd
 * @date 2025/3/25 05:26
 **/
@Component(IMetaFieldValidation.BEAN_PREFIX + MetaFieldValidation_Date.TYPE)
public class MetaFieldValidation_Date implements IMetaFieldValidation {

    static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    static final String TYPE = "Date";

    @Override
    public String getType() {
        return TYPE;
    }

    public boolean validate(Object fieldValue, Map<String, Object> args) {
        if (ObjectUtils.isNullOrEmptyStr(fieldValue)) {
            return true;
        }
        try {
            LocalDate parse = LocalDate.parse(fieldValue.toString(), FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
