package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 23:51
 **/
public class CatalogUtils {
    /**
     * 栏目父级ID分隔符
     */
    public static final String ANCESTORS_SPLITTER = ":";

    public static String formatCatalogPath(String path) {
        path = FileExUtils.normalizePath(path);
        return StringUtils.appendIfMissing(path, "/");
    }

    /**
     * 生成指定栏目的子栏目用的祖级字符串
     *
     * @param parentAncestors
     * @param catalogId
     * @return
     */
    public static String getCatalogAncestors(String parentAncestors, Long catalogId) {
        if (StringUtils.isNotEmpty(parentAncestors)) {
            return parentAncestors + ANCESTORS_SPLITTER + catalogId;
        }
        return catalogId.toString();
    }

    public static String getCatalogAncestors(CmsColumnDO parent, Long catalogId) {
        //return getCatalogAncestors(Objects.isNull(parent) ? null : parent.getAncestors(), catalogId);
        return "";
    }

    /**
     * 获取指定栏目所属顶级栏目ID
     *
     * @param catalog
     * @return
     */
    public static Long getTopCatalog(CmsColumnDO catalog) {
        //if (catalog.getId().toString().equals(catalog.getAncestors())) {
        //    return catalog.getCatalogId();
        //}
        //return Long.valueOf(catalog.getAncestors().substring(0, catalog.getAncestors().indexOf(ANCESTORS_SPLITTER)));
        return 0L;
    }

    /**
     * 获取栏目访问链接
     *
     * @param site
     * @param catalog
     * @param pageIndex
     * @param publishPipeCode
     * @param isPreview
     * @return
     */
    public static String getCatalogLink(CmsSiteDO site, CmsColumnDO catalog, int pageIndex, String publishPipeCode, boolean isPreview) {
        //if (catalog.getCatalogType().equals(CatalogType_Link.ID)) {
        //    return InternalUrlUtils.getActualUrl(catalog.getRedirectUrl(), publishPipeCode, isPreview);
        //}
        //if (isPreview) {
        //    String catalogPath = IInternalDataType.getPreviewPath(InternalDataType_Catalog.ID, catalog.getCatalogId(),
        //            publishPipeCode, pageIndex);
        //    return BackendContext.getValue() + catalogPath;
        //}
        //if (catalog.isStaticize()) {
        //    return site.getUrl(publishPipeCode) + catalog.getPath();
        //} else {
        //    String catalogPath = IInternalDataType.getViewPath(InternalDataType_Catalog.ID, catalog.getCatalogId(),
        //            publishPipeCode, pageIndex);
        //    return site.getUrl(publishPipeCode) + catalogPath;
        //}
        return "";
    }

    public static String getCatalogListLink(CmsSiteDO site, CmsColumnDO catalog, int pageIndex, String publishPipeCode, boolean isPreview) {
        //if (catalog.getCatalogType().equals(CatalogType_Link.ID)) {
        //    return InternalUrlUtils.getActualUrl(catalog.getRedirectUrl(), publishPipeCode, isPreview);
        //}
        //if (isPreview) {
        //    String catalogPath = IInternalDataType.getPreviewPath(InternalDataType_Catalog.ID, catalog.getCatalogId(),
        //            publishPipeCode, pageIndex);
        //    return BackendContext.getValue() + catalogPath + "&list=Y";
        //}
        //if (catalog.isStaticize()) {
        //    String link = site.getUrl(publishPipeCode) + catalog.getPath();
        //    if (StringUtils.isNotEmpty(catalog.getIndexTemplate(publishPipeCode))) {
        //        link = link + (pageIndex > 1 ? "list_" + pageIndex : "list") + StringUtils.DOT + site.getStaticSuffix(publishPipeCode);
        //    }
        //    return link;
        //} else {
        //    String catalogPath = IInternalDataType.getViewPath(InternalDataType_Catalog.ID, catalog.getCatalogId(),
        //            publishPipeCode, pageIndex);
        //    return site.getUrl(publishPipeCode) + catalogPath + "&list=Y";
        //}
        return "";
    }
}
