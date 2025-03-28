package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理Html文本内容中的内部链接
 * @date 2025/3/18 03:19
 **/
@Component
@RequiredArgsConstructor
public class ListHtmlInternalUrlFunction extends AbstractFunc {

    static final String FUNC_NAME = "listHtmlInternalUrl";

    private static final String DESC = "获取html文本中的iurl列表，例如：`${listHtmlInternalUrl(ArticleContent)}`";

    private static final String ARG1_NAME = "Html文本内容";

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

        String html = args[0].toString();
        Matcher matcher = InternalUrlUtils.InternalUrlTagPattern.matcher(html);
        List<String> list = new ArrayList<>();
        while (matcher.find()) {
            String iurl = matcher.group(1);
            String actualUrl = InternalUrlUtils.getActualUrl(iurl, context.getPublishPipeCode(), context.isPreview());
            list.add(actualUrl);
        }
        return list;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.String, true, null));
    }
}

