package cn.iocoder.yudao.module.cms.service.model.impl;

import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.module.cms.service.model.IMetaControlType;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 18:24
 **/
@Component(IMetaControlType.BEAN_PREFIX + MetaControlType_DateTime.TYPE)
public class MetaControlType_DateTime implements IMetaControlType {

    public static final String TYPE = "datetime";

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "日期时间选择框";
    }

    @Override
    public String valueAsString(Object obj) {
        if (Objects.isNull(obj)) {
            return null;
        }
        if (obj instanceof LocalDateTime ldt) {
            ldt.format(DateUtils.FORMAT_YYYY_MM_DD);
        } else if(obj instanceof LocalDate ldt) {
            ldt.format(DateUtils.FORMAT_YYYY_MM_DD);
        } else if (obj instanceof Date date) {
            return DateUtils.parseDateToStr(DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, date);
        }
        return IMetaControlType.super.valueAsString(obj);
    }

    @Override
    public Object stringAsValue(String valueStr) {
        try {
            Date date = DateUtils.parseDate(valueStr);
            return DateUtils.parseDateToStr(DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, date);
        } catch (Exception e) {
            return StringUtils.EMPTY;
        }
    }
}
