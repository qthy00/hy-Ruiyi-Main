package cn.iocoder.yudao.module.cms.template.impl.func;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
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
import java.util.Objects;

/**
 * @author Lilia
 * @Description Freemarker模板自定义函数：处理发布通道栏目URL
 * @date 2025/3/18 02:49
 **/
@Component
@RequiredArgsConstructor
public class CatalogUrlFunction extends AbstractFunc {

    private static final String FUNC_NAME = "catalogUrl";

    private static final String DESC = "获取栏目指定发布通道访问链接，例如：`${catalogUrl(Catalog.catalogId, 'h5')}";

    private static final String ARG1_NAME = "栏目ID";

    private static final String ARG2_NAME = "发布通道编码";

    private final CmsColumnService catalogService;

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
        long catalogId = ((SimpleNumber) args[0]).getAsNumber().longValue();
        CmsColumnDO catalog = catalogService.getCatalog(catalogId);
        if (Objects.isNull(catalog)) {
            return StringUtils.EMPTY;
        }
        String publishPipeCode = ((SimpleScalar) args[1]).getAsString();
        TemplateContext context = FreeMarkerUtils.getTemplateContext(Environment.getCurrentEnvironment());
        return catalogService.getCatalogLink(catalog, 1, publishPipeCode, context.isPreview());
    }

    @Override
    public List<FuncArg> getFuncArgs() {
        return List.of(new FuncArg(ARG1_NAME, FuncArgType.Long, true),
                new FuncArg(ARG2_NAME, FuncArgType.String, true));
    }
}

