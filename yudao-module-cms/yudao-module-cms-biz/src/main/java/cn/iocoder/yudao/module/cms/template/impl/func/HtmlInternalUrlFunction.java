package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理Html文本内容中的内部链接
 * @date 2025/3/18 03:12
 **/
@Component
@RequiredArgsConstructor
public class HtmlInternalUrlFunction extends AbstractFunc {

    static final String FUNC_NAME = "htmlInternalUrl";

    private static final String DESC = "将html文本中的内部链接地址“iurl://”解析为正常http(s)访问地址，例如：`${htmlInternalUrl(ArticleContent)}`";

    private static final String ARG1_NAME = "Html文本內容";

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
        return InternalUrlUtils.dealInternalUrl(simpleScalar.getAsString(), context.getPublishPipeCode(), context.isPreview());
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.String, true));
    }
}
