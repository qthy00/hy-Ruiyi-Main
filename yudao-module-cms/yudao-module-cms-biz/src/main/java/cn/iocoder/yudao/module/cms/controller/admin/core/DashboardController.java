package cn.iocoder.yudao.module.cms.controller.admin.core;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.config.properties.CmsProperties;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.CmsConfigurationDashboardVO;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.SiteStatVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.publish.IPublishStrategy;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.site.ISiteStatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 17:28
 **/
@Tag(name = "管理后台 - CMS首页看板数据")
@RestController
@RequestMapping("/cms/dashboard")
@Validated
@RequiredArgsConstructor
public class DashboardController {

    private final IPublishStrategy publishStrategy;

    private final CmsProperties properties;

    private final CmsSiteService siteService;

    private final ISiteStatService siteStatService;

    private final CmsPublishPipeService publishPipeService;

    @GetMapping("/config")
    @Operation(summary = "获取CMS参数")
    public CommonResult<CmsConfigurationDashboardVO> getCmsConfiguration() {

        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        Map<String, String> urls = new HashMap<>();
        publishPipeService.getPublishPipeList(siteId)
                .forEach(pp -> {
                   String url = site.getUrl(pp.getCode());
                   if(StringUtils.isNotEmpty(url) && !"/".equals(url)){
                       urls.put(pp.getName(), url);
                   }
                });

        String result = urls.entrySet()
                .stream()
                .map(entry -> entry.getKey() + "：" + entry.getValue())
                .collect(Collectors.joining("；"));

        CmsConfigurationDashboardVO vo = CmsConfigurationDashboardVO.builder()
                .publishStrategy(publishStrategy.getId())
                .resourceRoot(properties.getResourceRoot())
                .siteName(site.getName())
                .url(result)
                .build();
        return success(vo);
    }

    @GetMapping("/stat")
    @Operation(summary = "站点相关资源统计数据")
    public CommonResult<SiteStatVO> getSiteStat() {
        Long siteId = ServletUtils.getCurrentSite();
        return success(siteStatService.getSiteStat(siteId));
    }
}
