package cn.iocoder.yudao.module.cms.controller.admin.seo;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.baidu.BaiduSitemapService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/13 20:13
 **/
@Tag(name = "管理后台 - SEO控制器")
@RestController
@RequestMapping("/cms/seo")
@RequiredArgsConstructor
public class CmsSeoController {

    private final CmsSiteService siteService;

    private final BaiduSitemapService sitemapService;

    /**
     * 站点地图前端控制器
     *
     * @param siteId 站点ID
     * @return
     */
    @PostMapping("/sitemap/{siteId}")
    @Operation(summary = "站点地图")
    public CommonResult<String> generateSitemap(@PathVariable("siteId") Long siteId) {
        CmsSiteDO site = siteService.getSite(siteId);
        AsyncTask asyncTask = this.sitemapService.asyncGenerateSitemapXml(site);
        return success(asyncTask.getTaskId());
    }
}
