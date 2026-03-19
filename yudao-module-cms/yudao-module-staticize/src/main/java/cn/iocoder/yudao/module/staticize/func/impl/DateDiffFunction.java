package cn.iocoder.yudao.module.staticize.func.impl;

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

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：日期格式化
 * @date 2025/2/20 17:54
 **/
@Component
@RequiredArgsConstructor
public class DateDiffFunction extends AbstractFunc {

    static final String FUNC_NAME = "dateDiff";

    private static final String DESC = "返回指定日期与今天的差距，例如：`3天前`、`今天`、`还有5天`";
    private static final String ARG1_NAME = "日期时间";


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
        LocalDate targetDate = null;

        switch (args[0]) {
            case BeanModel model -> {
                Object obj = model.getWrappedObject();

                if (obj instanceof TemporalAccessor t) {
                    targetDate = LocalDate.from(t);
                } else if (obj instanceof Date date) {
                    targetDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                }
            }
            case SimpleScalar s -> {
                String value = s.getAsString();
                if (NumberUtils.isCreatable(value)) {
                    long millis = ObjectUtils.toLong(value);
                    targetDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate();
                } else {
                    // 尝试按常规格式解析
                    try {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND);
                        targetDate = LocalDate.parse(value, formatter);
                    } catch (DateTimeParseException e) {
                        return "格式错误";
                    }
                }
            }
            case SimpleNumber s -> {
                long millis = s.getAsNumber().longValue();
                targetDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate();
            }
            default -> {
            }
        }
        if (targetDate == null) {
            return args[0].toString();
        }

        LocalDate today = LocalDate.now();
        return ChronoUnit.DAYS.between(today, targetDate);
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.DateTime, true));
    }
}
