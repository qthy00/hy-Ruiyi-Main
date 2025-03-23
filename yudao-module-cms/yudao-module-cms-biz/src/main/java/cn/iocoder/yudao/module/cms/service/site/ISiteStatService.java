package cn.iocoder.yudao.module.cms.service.site;

import cn.iocoder.yudao.module.cms.controller.admin.core.vo.SiteStatVO;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/23 11:20
 **/
public interface ISiteStatService {

    /**
     * 获取站点相关资源统计数据
     *
     * @param siteId 站点ID
     * @return
     */
    SiteStatVO getSiteStat(Long siteId);
}
