package cn.iocoder.yudao.module.cms.service.core;

import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;

/**
 * @author Lilia
 * @Description 内容核心数据引用处理器
 * @date 2025/3/14 00:57
 **/
public interface ICoreDataHandler {

    default void onSiteExport(SiteExportContext context) {}

    default void onSiteImport(SiteImportContext context) {}
}
