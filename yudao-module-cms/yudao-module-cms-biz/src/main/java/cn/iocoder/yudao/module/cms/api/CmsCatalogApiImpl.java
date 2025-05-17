package cn.iocoder.yudao.module.cms.api;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.api.catalog.CmsCatalogApi;
import cn.iocoder.yudao.module.cms.api.catalog.dto.CmsCatalogDTO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:20
 **/
@Service
public class CmsCatalogApiImpl implements CmsCatalogApi {

    @Resource
    private CmsColumnService cmsColumnService;

    @Override
    public CmsCatalogDTO getCatalog(Long id) {
        CmsColumnDO catalog = cmsColumnService.getCatalog(id);
        return BeanUtils.toBean(catalog, CmsCatalogDTO.class);
    }

    @Override
    public CmsCatalogDTO getCatalogByAlias(String name) {
        CmsColumnDO catalog = cmsColumnService.getCatalogByAlias(ServletUtils.getCurrentSite(), name);
        return BeanUtils.toBean(catalog, CmsCatalogDTO.class);
    }
}
