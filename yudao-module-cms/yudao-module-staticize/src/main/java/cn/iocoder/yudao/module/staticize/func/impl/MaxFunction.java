package cn.iocoder.yudao.module.staticize.func.impl;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：最大值
 * @date 2025/2/20 18:03
 **/
@Component
@RequiredArgsConstructor
public class MaxFunction extends AbstractFunc {

    static final String FUNC_NAME = "max";

    private static final String DESC = "获取多个数字中最大的数字";

    private static final String ARG1_NAME = "多个数字参数或数组";

    private static final String ARG1_DESC = "获取多个数字中的最大值，如果传入数组会逐个提取数组中的数字进行对比。";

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
        if (StrUtils.isEmpty(args)) {
            return StringUtils.EMPTY;
        }
        List<Number> numbers = MinFunction.readNumbers(args);
        return Collections.max(numbers, Comparator.comparing(Number::doubleValue));
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.Array, true, ARG1_DESC)
        );
    }
}
