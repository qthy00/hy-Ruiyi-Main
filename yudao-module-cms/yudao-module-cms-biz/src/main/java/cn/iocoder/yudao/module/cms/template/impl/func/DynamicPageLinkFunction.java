package cn.iocoder.yudao.module.cms.template.impl.func;


import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.TemplateBooleanModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.UNSUPPORTED_DYNAMIC_PAGE_TYPE;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理内部链接
 * @date 2025/3/18 03:05
 **/
@Component
@RequiredArgsConstructor
public class DynamicPageLinkFunction extends AbstractFunc {

    static final String FUNC_NAME = "dynamicPageLink";

    private static final String DESC = "动态页面链接获取函数，例如：`${dynamicPageLink('Search')}`";

    private static final String ARG1_NAME = "动态页面类型";

    private static final String ARG2_NAME = "忽略`sid/pp`参数";


    private final Map<String, CmsDynamicPageTypeService> dynamicPageTypeMap;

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
        boolean ignoreBaseArg = true;
        if (args.length == 2) {
            ignoreBaseArg = ((TemplateBooleanModel) args[1]).getAsBoolean();
        }
        TemplateContext context = FreeMarkerUtils.getTemplateContext(Environment.getCurrentEnvironment());
        CmsDynamicPageTypeService dynamicPageType = this.dynamicPageTypeMap.get(CmsDynamicPageTypeService.BEAN_PREFIX + args[0].toString());
        if(Objects.isNull(dynamicPageType)){
            throw exception(UNSUPPORTED_DYNAMIC_PAGE_TYPE, args[0].toString());
        }

        String path = dynamicPageType.getRequestPath();
        if (context.isPreview()) {
            path += "?preview=true";
            path = TemplateUtils.appendTokenParameter(path, Environment.getCurrentEnvironment());
        }
        if (!ignoreBaseArg) {
            path += (path.contains("?") ? "&" : "?") + "sid=" + TemplateUtils.evalSiteId(Environment.getCurrentEnvironment())
                    + "&pp=" + context.getPublishPipeCode();
        }
        return path;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.String, true),
                new FuncArg(ARG2_NAME, FuncArgType.String, false, null, Boolean.TRUE.toString())
        );
    }
}
