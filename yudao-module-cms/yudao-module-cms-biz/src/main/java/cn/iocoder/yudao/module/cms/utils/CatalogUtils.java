package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.system.fixed.BackendContext;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Link;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Catalog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 23:51
 **/
@Slf4j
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
        return getCatalogAncestors(Objects.isNull(parent) ? null : parent.getParentList(), catalogId);
    }

    public static Set<Long> parseAncestorIds(Collection<String> parentListStrs) {
        return parentListStrs.stream()
                .filter(StringUtils::isNotBlank)
                .flatMap(str -> Arrays.stream(str.split(CatalogUtils.ANCESTORS_SPLITTER)))
                .filter(StringUtils::isNotBlank)
                .map(idStr -> {
                    try {
                        return Long.valueOf(idStr);
                    } catch (NumberFormatException e) {
                        log.error("[parseAncestorIds] catalogId({}) 格式错误", idStr, e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * 获取指定栏目所属顶级栏目ID
     *
     * @param catalog
     * @return
     */
    public static Long getTopCatalog(CmsColumnDO catalog) {
        if (catalog.getId().toString().equals(catalog.getParentList())) {
            return catalog.getId();
        }
        return Long.valueOf(catalog.getParentList().substring(0, catalog.getParentList().indexOf(ANCESTORS_SPLITTER)));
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
        if (catalog.getCatalogType().equals(CatalogType_Link.ID)) {
            return InternalUrlUtils.getActualUrl(catalog.getRedirectUrl(), publishPipeCode, isPreview);
        }
        if (isPreview) {
            String catalogPath = IInternalDataType.getPreviewPath(InternalDataType_Catalog.ID, catalog.getId(),
                    publishPipeCode, pageIndex);
            return BackendContext.getValue() + catalogPath;
        }
        if (catalog.isStaticize()) {
            return site.getUrl(publishPipeCode) + catalog.getClassUrl();
        } else {
            String catalogPath = IInternalDataType.getViewPath(InternalDataType_Catalog.ID, catalog.getId(),
                    publishPipeCode, pageIndex);
            return site.getUrl(publishPipeCode) + catalogPath;
        }
    }

    public static String getCatalogListLink(CmsSiteDO site,
                                            CmsColumnDO catalog,
                                            int pageIndex,
                                            String publishPipeCode,
                                            String contentType,
                                            String tag,
                                            boolean isPreview) {
        // 如果是链接类型栏目，直接返回跳转 URL
        if (catalog.getCatalogType().equals(CatalogType_Link.ID)) {
            return InternalUrlUtils.getActualUrl(catalog.getRedirectUrl(), publishPipeCode, isPreview);
        }
        // 如果是预览模式
        if (isPreview) {
            String catalogPath = IInternalDataType.getPreviewPath(InternalDataType_Catalog.ID, catalog.getId(),
                    publishPipeCode, pageIndex);
            return BackendContext.getValue() + appendQueryParams(catalogPath, contentType, tag);
        }
        // 如果是静态化栏目
        if (catalog.isStaticize()) {
            String basePath = StrUtils.ensureTrailingSlash(catalog.getClassUrl());
            String link = site.getUrl(publishPipeCode) + basePath;
            String staticSuffix = StrUtils.DOT + site.getStaticSuffix(publishPipeCode);

            if ("index".equals(contentType)) {
                link += "index";
            } else {
                link += "list";
                if (StringUtils.isNotEmpty(contentType) && !"list".equals(contentType)) {
                    link += "_" + contentType.toLowerCase();
                }
                if(StringUtils.isNotEmpty(tag)){
                    link += "_" + tag.toLowerCase();
                }
            }
            if (pageIndex > 1) {
                link += "_" + pageIndex;
            }
            return link + staticSuffix;
        }
        // 动态路径情况
        String dynamicPath = IInternalDataType.getViewPath(InternalDataType_Catalog.ID, catalog.getId(),
                publishPipeCode, pageIndex);
        return site.getUrl(publishPipeCode) + appendQueryParams(dynamicPath, contentType, tag);

    }

    private static String appendQueryParams(String basePath, String contentType, String tag) {
        StringBuilder sb = new StringBuilder(basePath);
        if (StringUtils.isNotEmpty(tag)) {
            sb.append(basePath.contains("?") ? "&" : "?").append("Tag=").append(tag);
        }
        if (StringUtils.isNotEmpty(contentType)) {
            sb.append(sb.toString().contains("?") ? "&" : "?").append("ContentType=").append(contentType);
        }
        return sb.toString();
    }

}
