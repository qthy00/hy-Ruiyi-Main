package cn.iocoder.yudao.module.cms.api;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.api.site.CmsSiteApi;
import cn.iocoder.yudao.module.cms.api.site.dto.CmsSiteDTO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 20:00
 **/
@Service
public class CmsSiteApiImpl implements CmsSiteApi {

    @Resource
    private CmsSiteService siteService;

    @Override
    public CmsSiteDTO getSite(Long siteId) {
        CmsSiteDO site = siteService.getSite(siteId);
        return BeanUtils.toBean(site, CmsSiteDTO.class);
    }
}
