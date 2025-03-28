package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.staticize.FreeMarkerUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import cn.iocoder.yudao.module.staticize.func.AbstractFunc;
import freemarker.core.Environment;
import freemarker.template.SimpleNumber;
import freemarker.template.SimpleScalar;
import freemarker.template.TemplateModelException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.util.List;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理发布通道站点URL
 * @date 2025/3/18 03:26
 **/
@Component
@RequiredArgsConstructor
public class SiteUrlFunction extends AbstractFunc {

    private static final String FUNC_NAME = "siteUrl";

    private static final String DESC = "获取站点指定发布通道访问链接，例如：`${siteUrl(Site.siteId, 'h5')}`";

    private static final String ARG1_NAME = "站点ID";

    private static final String ARG2_NAME = "发布通道编码";

    private final CmsSiteService siteService;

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
        if (args.length != 2) {
            return StringUtils.EMPTY;
        }
        long siteId = ((SimpleNumber) args[0]).getAsNumber().longValue();
        String publishPipeCode = ((SimpleScalar) args[1]).getAsString();
        TemplateContext context = FreeMarkerUtils.getTemplateContext(Environment.getCurrentEnvironment());
        return SiteUtils.getSiteLink(siteService.getSite(siteId), publishPipeCode, context.isPreview());
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.Long, true),
                new FuncArg(ARG2_NAME, FuncArgType.String, true));
    }
}
