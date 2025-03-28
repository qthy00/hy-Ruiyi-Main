package cn.iocoder.yudao.module.staticize.func.impl;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理内部链接
 * @date 2025/2/20 18:08
 **/
@Component
@RequiredArgsConstructor
public class URLParametersFunction extends AbstractFunc {

    static final String FUNC_NAME = "urlParameters";

    private static final String DESC = "URL参数解析函数，返回参数列表数组`[{\"name\":\"参数名\",\"value\":\"参数值\"},...]`";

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
        String url = args[0].toString();
        String queryString = StringUtils.substringAfter(url, "?");
        List<Map<String, String>> list = new ArrayList<>();
        StrUtils.splitToMap(queryString, "&", "=").forEach((k, v) -> {
            list.add(Map.of(
                    "name", k,
                    "value", v
            ));
        });
        return list;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg("URL", FuncArgType.String, true, null));
    }
}
