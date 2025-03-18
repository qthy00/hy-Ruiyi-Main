package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.module.cms.service.dynamicPage.DynamicPageHelper;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.TemplateBooleanModel;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：获取自定义动态模板链接
 * @date 2025/3/18 02:55
 **/
@Component
@RequiredArgsConstructor
public class CustomDynamicPageLinkFunction extends AbstractFunc {

    static final String FUNC_NAME = "customDynamicPageLink";

    private static final String DESC = "获取自定义动态模板页面链接，例如：`${customDynamicPageLink('Test','a=1&b=2',true)}`";

    private static final String ARG1_NAME = "自定义动态模板编码";

    private static final String ARG2_NAME = "链接参数";

    private static final String ARG3_NAME = "忽略`sid/pp`参数";

    private final DynamicPageHelper dynamicPageHelper;

    @Override
    public String getFuncName() {
        return FUNC_NAME;
    }

    @Override
    public String getDesc() {
        return DESC;
    }

    @Override
    public Object exec0(Object... args) throws Exception {
        if (args.length < 1) {
            return StringUtils.EMPTY;
        }
        String code = args[0].toString(); // 自动动态模板编码

        Environment env = Environment.getCurrentEnvironment();
        TemplateContext context = FreeMarkerUtils.getTemplateContext(env);
        Long siteId = TemplateUtils.evalSiteId(env);
        String path = this.dynamicPageHelper.getDynamicPagePath(siteId, code);
        if (StringUtils.isEmpty(path)) {
            throw new TemplateModelException("Unknown dynamic page code: " + code);
        }
        if (context.isPreview()) {
            path += "?preview=true";
            path = TemplateUtils.appendTokenParameter(path, Environment.getCurrentEnvironment());
        }
        if (args.length > 1) {
            String queryString = args[1].toString();
            path += (path.contains("?") ? "&" : "?") + queryString;
        }
        boolean ignoreBaseArg = true;
        if (args.length > 2) {
            ignoreBaseArg = ((TemplateBooleanModel) args[2]).getAsBoolean();
        }
        if (context.isPreview() || !ignoreBaseArg) {
            path += (path.contains("?") ? "&" : "?") + "sid=" + siteId + "&pp=" + context.getPublishPipeCode();
        }
        return path;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.String, true),
                new FuncArg(ARG2_NAME, FuncArgType.String, false),
                new FuncArg(ARG3_NAME, FuncArgType.String, false, null, Boolean.TRUE.toString())
        );
    }
}
