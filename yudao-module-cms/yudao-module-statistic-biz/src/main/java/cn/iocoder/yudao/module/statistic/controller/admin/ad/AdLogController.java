package cn.iocoder.yudao.module.statistic.controller.admin.ad;

import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdHourStatDO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdViewLogDO;
import cn.iocoder.yudao.module.statistic.dal.mysql.ad.AdClickLogMapper;
import cn.iocoder.yudao.module.statistic.dal.mysql.ad.AdHourStatMapper;
import cn.iocoder.yudao.module.statistic.dal.mysql.ad.AdViewLogMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Parameters;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.statistic.controller.admin.ad.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdClickLogDO;
import cn.iocoder.yudao.module.statistic.service.ad.AdvertisementStatService;

@Tag(name = "管理后台 - 广告统计数据收集")
@RestController
@RequestMapping("/statistic/ad")
@Validated
@RequiredArgsConstructor
public class AdLogController {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("yyyyMMddHH");

    private final CmsAdvertisementService advService;

    private final AdHourStatMapper advHourStatMapper;

    private final AdClickLogMapper adClickLogMapper;

    private final AdViewLogMapper adViewLogMapper;

    @GetMapping("/sum")
    @Operation(summary = "获得广告统计数据")
    @Parameters({
            @Parameter(name = "beginTime", description = "开始时间", example = "2022-07-01 00:00:00"),
            @Parameter(name = "endTime", description = "结束时间", example = "2022-07-01 00:00:00")
    })
    public CommonResult<List<AdHourStatDO>> getAdClickLog(@RequestParam(required = false) Date beginTime,
                                                        @RequestParam(required = false) Date endTime) {
        Long siteId = ServletUtils.getCurrentSite();
        String begin = Objects.isNull(beginTime) ? null : FORMAT.format(beginTime);
        String end = Objects.isNull(endTime) ? null : FORMAT.format(endTime);
        List<AdHourStatDO> list = this.advHourStatMapper.selectGroupByAdvId(siteId, begin, end);
        if (!list.isEmpty()) {
            Map<String, String> map = this.advService.getAdvertisementMap();
            list.forEach(l -> l.setAdName(map.get(l.getAdvertisementId().toString())));
        }
        return success(list);
    }

    @GetMapping("/chart")
    @Operation(summary = "获得广告统计图")
    @Parameters({
            @Parameter(name = "advertisementId", description = "广告编号", example = "1024"),
            @Parameter(name = "beginTime", description = "开始时间", example = "2022-07-01 00:00:00"),
            @Parameter(name = "endTime", description = "结束时间", example = "2022-07-01 00:00:00")
    })
    public CommonResult<?> getLineChartStatData(
            @RequestParam @Min(1) Long advertisementId,
            @RequestParam(required = false) Date beginTime,
            @RequestParam(required = false) Date endTime) {

        LambdaQueryWrapper<AdHourStatDO> q = new LambdaQueryWrapper<AdHourStatDO>()
                .eq(AdHourStatDO::getAdvertisementId, advertisementId)
                .gt(Objects.nonNull(beginTime), AdHourStatDO::getHour, beginTime)
                .gt(Objects.nonNull(endTime), AdHourStatDO::getHour, endTime)
                .orderByAsc(AdHourStatDO::getHour);
        List<AdHourStatDO> list = this.advHourStatMapper.selectList(q);

        if (!list.isEmpty()) {
            Map<String, String> map = this.advService.getAdvertisementMap();
            list.forEach(l -> l.setAdName(map.get(l.getAdvertisementId().toString())));
        }
        Map<String, AdHourStatDO> collect = list.stream().collect(Collectors.toMap(AdHourStatDO::getHour, s -> s));

        List<String> xAxisData = new ArrayList<>();
        Map<String, List<Long>> lineData = new HashMap<>();
        List<Long> clickData = new ArrayList<>();
        List<Long> viewData = new ArrayList<>();

        while (!beginTime.after(endTime)) {
            String hourStr = DateUtils.parseDateToStr("yyyyMMddHH", beginTime);
            xAxisData.add(hourStr);

            AdHourStatDO stat = collect.get(hourStr);
            clickData.add(Objects.isNull(stat) ? 0 : stat.getClick());
            viewData.add(Objects.isNull(stat) ? 0 : stat.getView());

            beginTime = org.apache.commons.lang3.time.DateUtils.addHours(beginTime, 1);
        }
        lineData.put("Click", clickData);
        lineData.put("View", viewData);
        return success(Map.of("xAxisData", xAxisData, "lineData", lineData));
    }


    @GetMapping("/click")
    @Operation(summary = "获得广告点击数据")
    public CommonResult<PageResult<AdClickLogDO>> listAdClickLogs(PageParam param) {
        Long siteId = ServletUtils.getCurrentSite();
        LambdaQueryWrapperX<AdClickLogDO> wrapper = new LambdaQueryWrapperX<AdClickLogDO>()
                .eqIfPresent(AdClickLogDO::getSiteId, siteId)
                .orderByDesc(AdClickLogDO::getLogId);
        PageResult<AdClickLogDO> page = adClickLogMapper.selectPage(param, wrapper);
        if(!page.getList().isEmpty()){
            Map<String, String> map = this.advService.getAdvertisementMap();
            page.getList().forEach(l -> l.setAdName(map.get(l.getAdId().toString())));
        }
        return success(page);
    }



    @GetMapping("/view")
    @Operation(summary = "获得广告浏览日志")
    @PreAuthorize("@ss.hasPermission('statistic:ad-click-log:query')")
    public CommonResult<PageResult<AdViewLogDO>> listAdViewLogs(PageParam param) {
        Long siteId = ServletUtils.getCurrentSite();
        LambdaQueryWrapperX<AdViewLogDO> wrapper = new LambdaQueryWrapperX<AdViewLogDO>()
                .eqIfPresent(AdViewLogDO::getSiteId, siteId)
                .orderByDesc(AdViewLogDO::getLogId);
        PageResult<AdViewLogDO> page = adViewLogMapper.selectPage(param, wrapper);
        if(!page.getList().isEmpty()){
            Map<String, String> map = this.advService.getAdvertisementMap();
            page.getList().forEach(l -> l.setAdName(map.get(l.getAdId().toString())));
        }
        return success(page);
    }

}