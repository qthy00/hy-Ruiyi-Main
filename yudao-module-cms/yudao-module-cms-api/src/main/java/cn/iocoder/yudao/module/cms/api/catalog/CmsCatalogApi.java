package cn.iocoder.yudao.module.cms.api.catalog;

import cn.iocoder.yudao.module.cms.api.catalog.dto.CmsCatalogDTO;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:15
 **/
public interface CmsCatalogApi {

    CmsCatalogDTO getCatalog(Long id);

    CmsCatalogDTO getCatalogByAlias(String name);
}
