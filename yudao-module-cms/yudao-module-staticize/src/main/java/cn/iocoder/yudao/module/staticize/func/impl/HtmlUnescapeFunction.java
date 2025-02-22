package cn.iocoder.yudao.module.staticize.func.impl;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.utils.HtmlUtils;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：Html特殊字符串反转义
 * @date 2025/2/20 18:02
 **/
@Component
@RequiredArgsConstructor
public class HtmlUnescapeFunction extends AbstractFunc {

    static final String FUNC_NAME = "htmlUnescape";

    private static final String DESC = "HTML特殊字符反转义函数";

    private static final String ARG1_NAME = "待处理字符串";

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
        String str = args[0].toString();
        return HtmlUtils.htmlUnescape(str);
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.String, true)
        );
    }
}
