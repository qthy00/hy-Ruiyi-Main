package cn.iocoder.yudao.module.cms.dynamic.service.impl;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dynamic.service.IDynamicPageInitData;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/22 11:21
 **/
@RequiredArgsConstructor
@Component(IDynamicPageInitData.BEAN_PREFIX + PaginationDynamicPageInitData.TYPE)
public class PaginationDynamicPageInitData implements IDynamicPageInitData {

    public static final String TYPE = "Pagination";

    public final static String ATTR_CATALOG_ID = "catalogId";

    private final CmsColumnService catalogService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getName() {
        return "分页参数";
    }

    @Override
    public void initTemplateData(TemplateContext context, Map<String, String> parameters) {
        int pageIndex = MapUtils.getIntValue(parameters, "pi", 1);
        context.setPageIndex(pageIndex);

        long catalogId = MapUtils.getLongValue(parameters, ATTR_CATALOG_ID);
        if (IdUtils.validate(catalogId)) {
            CmsColumnDO catalog = this.catalogService.getCatalog(catalogId);
            context.getVariables().put(TemplateUtils.TemplateVariable_Catalog, catalog);
        }

    }
}
