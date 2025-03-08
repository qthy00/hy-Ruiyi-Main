package cn.iocoder.yudao.module.staticize.func.impl;


import cn.iocoder.yudao.framework.common.util.html.HtmlUtil;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 17:50
 **/
@Component
@RequiredArgsConstructor
public class ClearHtmlTagFunction extends AbstractFunc {

    private static final String FUNC_NAME = "clearHtmlTag";

    private static final String DESC = "清除Html标签，例如：`${clearHtmlTag(ArticleContent)}`";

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
        if (args.length != 1 || Objects.isNull(args[0])) {
            return StringUtils.EMPTY;
        }
        SimpleScalar simpleScalar = (SimpleScalar) args[0];
        return HtmlUtil.clean(simpleScalar.getAsString());
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.String, true, null));
    }
}
