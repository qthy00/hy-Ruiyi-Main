package cn.iocoder.yudao.module.statistic.controller.admin.baidu;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.statistic.baidu.BaiduTjMetrics;
import cn.iocoder.yudao.module.statistic.baidu.BaiduTongjiConfig;
import cn.iocoder.yudao.module.statistic.baidu.api.*;
import cn.iocoder.yudao.module.statistic.baidu.dto.BaiduSourceAllDTO;
import cn.iocoder.yudao.module.statistic.baidu.dto.BaiduSourceEngineDTO;
import cn.iocoder.yudao.module.statistic.baidu.dto.BaiduSourceSearchWordDTO;
import cn.iocoder.yudao.module.statistic.baidu.dto.BaiduTimeTrendDTO;
import cn.iocoder.yudao.module.statistic.properties.BaiduTjAccessTokenProperty;
import cn.iocoder.yudao.module.statistic.properties.BaiduTjDomainProperty;
import cn.iocoder.yudao.module.statistic.service.ICmsStatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description 百度统计数据
 * @date 2025/3/22 02:38
 **/
@Tag(name = "管理后台 - 百度统计数据")
@RestController
@RequestMapping("/cms/stat/baidu")
@Validated
@RequiredArgsConstructor
public class BaiduTongjiController {

    private final CmsSiteService siteService;

    private final ICmsStatService cmsStatService;


    @PutMapping("/refreshToken")
    @Operation(summary = "刷新TOKEN")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    public CommonResult<Boolean> refreshAccessToken() {
        Long siteId = ServletUtils.getCurrentSite();
        this.cmsStatService.refreshBaiduAccessToken(siteId);
        return success(true);
    }

    @GetMapping("/sites")
    @Operation(summary = "站点列表")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    public CommonResult<List<SiteListResponse.BaiduSite>> getSiteList() {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        BaiduTongjiConfig config = BaiduTongjiConfig.read(site.getConfigProps());
        if (StringUtils.isEmpty(config.getAccessToken())) {
            return success(List.of());
        }
        SiteListApi siteListApi = SiteListApi.builder()
                .access_token(config.getAccessToken())
                .build();
        SiteListResponse siteListResponse = siteListApi.get();
        if (!siteListResponse.isSuccess()) {
            return success(List.of()); // 不返回错误了，直接返回空数组
        }
        String[] domains = BaiduTjDomainProperty.getValue(site.getConfigProps());
        List<SiteListResponse.BaiduSite> list = siteListResponse.getList().stream()
                .filter(vo -> ArrayUtils.contains(domains, vo.getDomain())).toList();
        return success(list);
    }


    @GetMapping("/trendOverview")
    @Operation(summary = "趋势概览数据")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    @Parameters({
            @Parameter(name = "bdSiteId", description = "百度站点ID", required = true),
            @Parameter(name = "startDate", description = "开始时间", required = true),
            @Parameter(name = "endDate", description = "结束时间", required = true)
    })
    public CommonResult<?> getSiteOverviewTrendReport(@RequestParam Long bdSiteId,
                                                      @RequestParam LocalDateTime startDate,
                                                      @RequestParam LocalDateTime endDate) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        String accessToken = BaiduTjAccessTokenProperty.getValue(site.getConfigProps());
        if (StringUtils.isBlank(accessToken)) {
            return success(null);
        }
        List<BaiduTjMetrics> metrics = List.of(BaiduTjMetrics.pv_count,
                                                BaiduTjMetrics.visitor_count,
                                                BaiduTjMetrics.ip_count,
                                                BaiduTjMetrics.avg_visit_time);
        OverviewGetTimeTrendRptApi request = OverviewGetTimeTrendRptApi.builder()
                .access_token(accessToken)
                .site_id(bdSiteId.toString())
                .start_date(startDate.format(DateUtils.FORMAT_YYYYMMDD))
                .end_date(endDate.format(DateUtils.FORMAT_YYYYMMDD))
                .metrics(metrics)
                .build();
        OverviewGetTimeTrendRptResponse response = request.request();
        if (!response.isSuccess()) {
            return error(1-60-404,response.getError_msg());
        }
        return success(response);
    }


    @GetMapping("/districtOverview")
    @Operation(summary = "区域分布概览数据")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    @Parameters({
            @Parameter(name = "bdSiteId", description = "百度站点ID", required = true),
            @Parameter(name = "startDate", description = "开始时间", required = true),
            @Parameter(name = "endDate", description = "结束时间", required = true)
    })
    public CommonResult<?> getSiteOverviewDistrctReport(@RequestParam Long bdSiteId,
                                                        @RequestParam LocalDateTime startDate,
                                                        @RequestParam LocalDateTime endDate) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        String accessToken = BaiduTjAccessTokenProperty.getValue(site.getConfigProps());
        if (StringUtils.isBlank(accessToken)) {
            return success(null);
        }
        OverviewGetDistrictRptApi api = OverviewGetDistrictRptApi.builder()
                .access_token(accessToken)
                .site_id(bdSiteId.toString())
                .start_date(startDate.format(DateUtils.FORMAT_YYYYMMDD))
                .end_date(endDate.format(DateUtils.FORMAT_YYYYMMDD))
                .build();
        OverviewGetDistrictRptResponse response = api.request();
        if (!response.isSuccess()) {
            return error(1-60-405,response.getError_msg());
        }
        return success(response);
    }

    @GetMapping("/otherOverview")
    @Operation(summary = "其他概览数据")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    @Parameters({
            @Parameter(name = "bdSiteId", description = "百度站点ID", required = true),
            @Parameter(name = "startDate", description = "开始时间", required = true),
            @Parameter(name = "endDate", description = "结束时间", required = true)
    })
    public CommonResult<?> getSiteOtherOverviewDatas(@RequestParam Long bdSiteId,
                                                     @RequestParam LocalDateTime startDate,
                                                     @RequestParam LocalDateTime endDate) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        String accessToken = BaiduTjAccessTokenProperty.getValue(site.getConfigProps());
        if (StringUtils.isBlank(accessToken)) {
            return success(null);
        }
        OverviewGetCommonTrackRptApi api = OverviewGetCommonTrackRptApi.builder()
                .access_token(accessToken)
                .site_id(bdSiteId.toString())
                .start_date(startDate.format(DateUtils.FORMAT_YYYYMMDD))
                .end_date(endDate.format(DateUtils.FORMAT_YYYYMMDD))
                .build();
        OverviewGetCommonTrackRptResponse request = api.request();
        if (!request.isSuccess()) {
            return error(1-60-406,request.getError_msg());
        }
        return success(request);
//		Map<String, BaiduOverviewReportVO> siteOverviewOthers = BaiduTongjiUtils.getSiteOverviewOthers(accessToken,
//				bdSiteId, startDate, endDate);
//		Map<String, List<Map<String, Object>>> datas = siteOverviewOthers.entrySet().stream().map(e -> {
//			Map<String, List<Map<String, Object>>> map = Map.of(e.getKey(),
//					BaiduTongjiUtils.parseOverviewReportToTableData(e.getValue()));
//			return map.entrySet().iterator().next();
//		}).collect(Collectors.toMap(e -> e.getKey(), e -> e.getValue()));
//		return R.ok(datas);
    }


    @GetMapping("/timeTrend")
    @Operation(summary = "时间趋势")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    public CommonResult<?> getSiteTimeTrend(@Validated BaiduTimeTrendDTO dto) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        String accessToken = BaiduTjAccessTokenProperty.getValue(site.getConfigProps());
        if (StringUtils.isBlank(accessToken)) {
            return success(null);
        }
        if (StringUtils.isEmpty(dto.getGran())) {
            dto.setGran("day");
        }
        List<BaiduTjMetrics> metrics = List.of(
                BaiduTjMetrics.pv_count,
                BaiduTjMetrics.ip_count,
                BaiduTjMetrics.visitor_count,
                BaiduTjMetrics.visit_count
        );
        TrendTimeAApi request = TrendTimeAApi.builder()
                .access_token(accessToken)
                .site_id(dto.getSiteId().toString())
                .start_date(dto.getStartDate().format(DateUtils.FORMAT_YYYYMMDD))
                .end_date(dto.getEndDate().format(DateUtils.FORMAT_YYYYMMDD))
                .metrics(metrics)
                .gran(dto.getGran())
                .area(dto.getArea())
                .clientDevice(dto.getDeviceType())
                .source(dto.getSource())
                .visitor(dto.getVisitor())
                .build();
        TrendTimeAResponse response = request.request();
        if (!response.isSuccess()) {
            return error(1-60-407,response.getError_msg());
        }
        return success(response);
    }


    @GetMapping("/sourceAll")
    @Operation(summary = "来源统计")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    public CommonResult<?> getSiteSourceAll(@Validated BaiduSourceAllDTO dto) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        String accessToken = BaiduTjAccessTokenProperty.getValue(site.getConfigProps());
        if (StringUtils.isBlank(accessToken)) {
            return success(null);
        }
        List<BaiduTjMetrics> metrics = List.of(
                BaiduTjMetrics.pv_count,
                BaiduTjMetrics.pv_ratio,
                BaiduTjMetrics.visitor_count,
                BaiduTjMetrics.new_visitor_count,
                BaiduTjMetrics.new_visitor_ratio,
                BaiduTjMetrics.ip_count,
                BaiduTjMetrics.bounce_ratio,
                BaiduTjMetrics.avg_visit_time,
                BaiduTjMetrics.avg_visit_pages
        );
        SourceAllAApi request = SourceAllAApi.builder()
                .access_token(accessToken)
                .site_id(dto.getSiteId().toString())
                .start_date(dto.getStartDate().format(DateUtils.FORMAT_YYYYMMDD))
                .end_date(dto.getEndDate().format(DateUtils.FORMAT_YYYYMMDD))
                .metrics(metrics)
                .viewType(dto.getViewType())
                .clientDevice(dto.getClientDevice())
                .visitor(dto.getVisitor())
                .build();
        SourceAllAResponse response = request.request();
        if (!response.isSuccess()) {
            return error(1-60-408,response.getError_msg());
        }
        return success(response);
    }

    @GetMapping("/sourceEngine")
    @Operation(summary = "搜索引擎来源统计")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    public CommonResult<?> getSiteSourceEngine(@Validated BaiduSourceEngineDTO dto) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        String accessToken = BaiduTjAccessTokenProperty.getValue(site.getConfigProps());
        if (StringUtils.isBlank(accessToken)) {
            return success(null);
        }
        List<BaiduTjMetrics> metrics = List.of(
                BaiduTjMetrics.pv_count,
                BaiduTjMetrics.pv_ratio,
                BaiduTjMetrics.visitor_count,
                BaiduTjMetrics.new_visitor_count,
                BaiduTjMetrics.new_visitor_ratio,
                BaiduTjMetrics.ip_count,
                BaiduTjMetrics.bounce_ratio,
                BaiduTjMetrics.avg_visit_time,
                BaiduTjMetrics.avg_visit_pages
        );
        SourceEngineAApi request = SourceEngineAApi.builder()
                .access_token(accessToken)
                .site_id(dto.getSiteId().toString())
                .start_date(dto.getStartDate().format(DateUtils.FORMAT_YYYYMMDD))
                .end_date(dto.getEndDate().format(DateUtils.FORMAT_YYYYMMDD))
                .metrics(metrics)
                .area(dto.getArea())
                .clientDevice(dto.getClientDevice())
                .visitor(dto.getVisitor())
                .build();
        SourceEngineAResponse response = request.request();
        if (!response.isSuccess()) {
            return error(1-60-409,response.getError_msg());
        }
        return success(response);
    }

    @GetMapping("/sourceSearchWord")
    @Operation(summary = "搜索词来源统计")
    @PreAuthorize("@ss.hasPermission('statistic:baidu:query')")
    public CommonResult<?> getSiteSourceSearchWord(@Validated BaiduSourceSearchWordDTO dto) {
        Long siteId = ServletUtils.getCurrentSite();
        CmsSiteDO site = siteService.getSite(siteId);
        String accessToken = BaiduTjAccessTokenProperty.getValue(site.getConfigProps());
        if (StringUtils.isBlank(accessToken)) {
            return success(null);
        }
        SourceSearchWordAApi request = SourceSearchWordAApi.builder()
                .access_token(accessToken)
                .site_id(dto.getSiteId().toString())
                .start_date(dto.getStartDate().format(DateUtils.FORMAT_YYYYMMDD))
                .end_date(dto.getEndDate().format(DateUtils.FORMAT_YYYYMMDD))
                .source(dto.getSource())
                .clientDevice(dto.getClientDevice())
                .visitor(dto.getVisitor())
                .build();
        SourceSearchWordAResponse response = request.request();
        if (!response.isSuccess()) {
            return error(1-60-410,response.getError_msg());
        }
        return success(response);
    }

}
