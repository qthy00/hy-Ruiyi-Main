package cn.iocoder.yudao.module.statistic.controller.app.ad;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.redis.AdMonitoredDAO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import cn.iocoder.yudao.module.statistic.service.AdClickStatEventHandler;
import cn.iocoder.yudao.module.statistic.service.AdViewStatEventHandler;
import cn.iocoder.yudao.module.stat.core.StatEvent;
import cn.iocoder.yudao.module.stat.service.impl.StatEventService;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/25 11:12
 **/
@Slf4j
@Tag(name = "用户App - 广告统计数据收集")
@RestController
@RequestMapping("/statistic/ad")
@Validated
@RequiredArgsConstructor
public class AppAdLogController {

    private final StatEventService statEventService;

    private final CmsAdvertisementService advertisementService;

    private final AdMonitoredDAO adMonitoredDAO;

    @GetMapping("/redirect")
    @Operation(summary = "页面跳转")
    public void statAndRedirect(@RequestParam("sid") Long siteId,
                                @RequestParam("aid") Long advertisementId,
                                HttpServletResponse response) throws IOException {
        if (!IdUtils.validate(siteId) || !IdUtils.validate(advertisementId)) {
            log.warn("Invalid sid/aid: sid = {}, aid = {}", siteId, advertisementId);
            return;
        }

        String redirectUrl = advertisementService.getRedirectUrlByAdId(siteId, advertisementId);
        if (StringUtils.isEmpty(redirectUrl)) {
            // TODO 跳转公共错误页面
            response.getWriter().write("Invalid advertisement.");
            return;
        }

        dealAdClick(siteId, advertisementId, AdClickStatEventHandler.TYPE);
        response.sendRedirect(URLDecoder.decode(redirectUrl, StandardCharsets.UTF_8));
    }

    @GetMapping("/click")
    @Operation(summary = "广告点击")
    public void adClick(@RequestParam("sid") Long siteId,
                        @RequestParam("aid") Long advertisementId) {
        if (!IdUtils.validate(siteId) || !IdUtils.validate(advertisementId)) {
            log.warn("Invalid sid/aid: sid = {}, aid = {}", siteId, advertisementId);
            return;
        }
        Boolean hasAd = adMonitoredDAO.hasMapKey(advertisementId);
        if (!hasAd) {
            log.warn("Invalid advertisement id: {}", advertisementId);
            return;
        }
        dealAdClick(siteId, advertisementId, AdClickStatEventHandler.TYPE);
    }



    @GetMapping("/view")
    @Operation(summary = "广告浏览")
    public void adView(@RequestParam("sid") Long siteId,
                       @RequestParam("aid") Long advertisementId) {
        if (!IdUtils.validate(siteId) || !IdUtils.validate(advertisementId)) {
            log.warn("Invalid sid/aid: sid = {}, aid = {}", siteId, advertisementId);
            return;
        }
        Boolean hasAd = adMonitoredDAO.hasMapKey(advertisementId);
        if (!hasAd) {
            log.warn("Invalid advertisement id: {}", advertisementId);
            return;
        }
        dealAdClick(siteId, advertisementId, AdViewStatEventHandler.TYPE);
    }


    private void dealAdClick(Long siteId, Long advertisementId, String type) {
        StatEvent evt = new StatEvent();
        evt.setType(type);
        ObjectNode objectNode = JsonUtils.objectNode();
        objectNode.put("sid", siteId);
        objectNode.put("aid", advertisementId);
        evt.setData(objectNode);
        evt.setEvtTime(LocalDateTime.now());
        evt.fillRequestData(ServletUtils.getRequest());
        statEventService.dealStatEvent(evt);
    }
}
