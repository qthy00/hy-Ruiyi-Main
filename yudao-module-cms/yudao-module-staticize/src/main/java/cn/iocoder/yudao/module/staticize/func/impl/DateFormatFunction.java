package cn.iocoder.yudao.module.staticize.func.impl;

import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.ext.beans.BeanModel;
import freemarker.template.SimpleNumber;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：日期格式化
 * @date 2025/2/20 17:54
 **/
@Component
@RequiredArgsConstructor
public class DateFormatFunction extends AbstractFunc {

    static final String FUNC_NAME = "dateFormat";

    private static final String DESC = "日期格式化，例如：`${dateFormat(content.publishDate,'yyyy-MM')}`";

    private static final String ARG1_NAME = "日期时间";

    private static final String ARG2_NAME = "格式化字符串";

    private static final SimpleDateFormat DEFAULT_SIMPLE_DATE_FORMAT = new SimpleDateFormat(
            DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND);

    @Override
    public String getFuncName() {
        return FUNC_NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
    }

    @Override
    public Object exec0(Object... args) throws TemplateModelException {
        if (args.length < 1 || Objects.isNull(args[0])) {
            return StringUtils.EMPTY;
        }
        if (args[0] instanceof BeanModel model) {
            Object obj = model.getWrappedObject();

            if (obj instanceof TemporalAccessor t) {
                if (args.length > 1) {
                    return DateTimeFormatter.ofPattern(args[1].toString()).format(t);
                } else {
                    return DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(t);
                }
            } else if (obj instanceof Date d) {
                if (args.length > 1) {
                    String formatStr = ObjectUtils.toStr(args[1], DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND);
                    return DateUtils.parseDateToStr(formatStr, d);
                } else {
                    return DEFAULT_SIMPLE_DATE_FORMAT.format(d);
                }
            }
        } else if (args[0] instanceof SimpleScalar s) {
            String value = s.getAsString();
            if (NumberUtils.isCreatable(value)) {
                LocalDateTime dateTime = Instant.ofEpochMilli(ObjectUtils.toLong(value))
                        .atZone(ZoneId.systemDefault()).toLocalDateTime();
                return DateTimeFormatter.ofPattern(args[1].toString()).format(dateTime);
            }
        } else if (args[0] instanceof SimpleNumber s) {
            long value = s.getAsNumber().longValue();
            LocalDateTime dateTime = Instant.ofEpochMilli(value)
                    .atZone(ZoneId.systemDefault()).toLocalDateTime();
            return DateTimeFormatter.ofPattern(args[1].toString()).format(dateTime);
        }
        return args[0].toString();
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.DateTime, true),
                new FuncArg(ARG2_NAME, FuncArgType.String, false, null, "yyyy-MM-dd HH:mm:ss"));
    }
}
