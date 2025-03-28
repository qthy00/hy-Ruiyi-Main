package cn.iocoder.yudao.module.staticize.func;

import freemarker.template.TemplateMethodModelEx;
import freemarker.template.TemplateModelException;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 17:49
 **/
public abstract class AbstractFunc implements IFunction, TemplateMethodModelEx {
    @Override
    public Object exec(List args) throws TemplateModelException {
        try {
            return exec0(args.toArray());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public abstract Object exec0(Object... args) throws Exception;
}
