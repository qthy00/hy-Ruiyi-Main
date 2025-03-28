package cn.iocoder.yudao.module.staticize.func.impl;

import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.SimpleNumber;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：随机数
 * @date 2025/2/20 18:07
 **/
@Component
@RequiredArgsConstructor
public class RandomIntFunction extends AbstractFunc {

    static final String FUNC_NAME = "randomInt";

    private static final String DESC = "获取指定范围随机数，例如：`${randomInt(10,100)}`";

    private static final String ARG1_NAME = "随机数范围最（大/小）值";

    private static final String ARG1_DESC = "单个参数时表示[0, arg1)，双参数表示[arg1, arg2)。";

    private static final String ARG2_NAME = "随机数范围最大值";

    private static final RandomGenerator random = RandomGeneratorFactory.getDefault().create();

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
        if (args.length < 1) {
            return StringUtils.EMPTY;
        }
        int origin = ((SimpleNumber) args[0]).getAsNumber().intValue();
        if (args.length == 1) {
            return random.nextInt(origin);
        } else if (args.length == 2) {
            int bound = ((SimpleNumber) args[1]).getAsNumber().intValue();
            return random.nextInt(origin, bound);
        }
        return StringUtils.EMPTY;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.Int, true, ARG1_DESC),
                new FuncArg(ARG2_NAME, FuncArgType.Int, false));
    }
}
