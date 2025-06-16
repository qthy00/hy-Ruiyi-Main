package cn.iocoder.yudao.module.cms.template.impl;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.property.impl.CatalogPageSizeProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.template.ITemplateType;

import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 17:14
 **/
@RequiredArgsConstructor
@Component(ITemplateType.BEAN_NAME_PREFIX + CatalogTemplateType.TypeId)
public class CatalogTemplateType implements ITemplateType {

    public final static String TypeId = "CatalogIndex";

    @Resource
    private CmsSiteService siteService;
    @Resource
    private CmsColumnService catalogService;

    @Override
    public String getId() {
        return TypeId;
    }

    @Override
    public void initTemplateData(Object dataId, TemplateContext context, Long catalogId) {
        CmsColumnDO catalog = catalogService.getCatalog(ObjectUtils.toLong(dataId));
        CmsSiteDO site = siteService.getSite(catalog.getSiteId());
        TemplateUtils.addCatalogVariables(site, catalog, context);

        int pageSize = CatalogPageSizeProperty.getValue(catalog.getConfigProps(), site.getConfigProps());
        context.setPageSize(pageSize);
    }
}

