package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理内部链接
 * @date 2025/3/18 03:18
 **/
@Component
@RequiredArgsConstructor
public class InternalUrlFunction extends AbstractFunc {

    static final String FUNC_NAME = "internalUrl";

    private static final String DESC = "将内部链接“iurl://”解析为正常http(s)访问地址，例如：`${internalUrl(content.redirectUrl)}`";

    private static final String ARG1_NAME = "內部鏈接（iurl://）";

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
        TemplateContext context = FreeMarkerUtils.getTemplateContext(Environment.getCurrentEnvironment());
        SimpleScalar simpleScalar = (SimpleScalar) args[0];
        if (Objects.isNull(simpleScalar)) {
            return StringUtils.EMPTY;
        }
        try {
            return InternalUrlUtils.getActualUrl(simpleScalar.getAsString(), context.getPublishPipeCode(), context.isPreview());
        } catch (Exception e) {
            throw new TemplateModelException(e);
        }
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.String, true, null));
    }

    @Override
    public List<String> getAliases() {
        return List.of("iurl");
    }
}

