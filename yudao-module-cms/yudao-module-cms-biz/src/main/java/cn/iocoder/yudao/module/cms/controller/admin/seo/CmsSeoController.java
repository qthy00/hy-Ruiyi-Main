package cn.iocoder.yudao.module.cms.controller.admin.seo;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.baidu.BaiduPushService;
import cn.iocoder.yudao.module.cms.service.baidu.BaiduSitemapService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    private final BaiduPushService baiduPushService;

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

    @PostMapping("/baidu_push")
    @Operation(summary = "百度推送")
    public CommonResult<?> pushToBaidu(@RequestBody @NotEmpty List<Long> contentIds) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        List<BaiduPushService.BaiduPushResult> results = this.baiduPushService.pushContents(site, contentIds);
        return success(results);
    }
}
