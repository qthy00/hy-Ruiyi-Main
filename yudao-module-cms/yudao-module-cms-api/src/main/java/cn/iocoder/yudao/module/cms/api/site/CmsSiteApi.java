package cn.iocoder.yudao.module.cms.api.site;

import cn.iocoder.yudao.module.cms.api.site.dto.CmsSiteDTO;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 19:58
 **/
public interface CmsSiteApi {
    CmsSiteDTO getSite(Long siteId);

}
