package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.SimpleNumber;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：获取内容分页链接
 * @date 2025/3/18 02:52
 **/
@Component
@RequiredArgsConstructor
public class ContentPageLinkFunction extends AbstractFunc {

    private static final String FUNC_NAME = "contentPageLink";

    private static final String DESC = "获取内容分页链接，例如：`${contentPageLink(content.link, 2)}`";

    private static final String ARG1_NAME = "内容链接";

    private static final String ARG2_NAME = "页码";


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
        if (args.length == 0) {
            return StringUtils.EMPTY;
        }
        String link = args[0].toString();
        if (args.length == 1) {
            return link;
        }
        int pageNumber = ((SimpleNumber) args[1]).getAsNumber().intValue();
        if(pageNumber <= 1) {
            return link;
        }
        TemplateContext context = FreeMarkerUtils.getTemplateContext(Environment.getCurrentEnvironment());
        if (context.isPreview()) {
            link += "&pi=" + pageNumber;
        } else {
            int dotIndex = link.lastIndexOf(StrUtils.DOT);
            link = link.substring(0, dotIndex) + "_" + pageNumber + link.substring(dotIndex);
        }
        return link;
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(
                new FuncArg(ARG1_NAME, FuncArgType.String, true),
                new FuncArg(ARG2_NAME, FuncArgType.Int, true)
        );
    }
}
