package cn.iocoder.yudao.module.statistic.controller.app.ad;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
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

    @GetMapping("/redirect")
    @Operation(summary = "页面跳转")
    public void statAndRedirect(@RequestParam("sid") Long siteId,
                                @RequestParam("aid") Long advertisementId,
                                @RequestParam("url") String redirectUrl,
                                HttpServletResponse response) throws IOException {
        this.adClick(siteId, advertisementId);
        response.sendRedirect(URLDecoder.decode(redirectUrl, StandardCharsets.UTF_8));
    }

    @GetMapping("/click")
    @Operation(summary = "广告点击")
    public void adClick(@RequestParam("sid") Long siteId, @RequestParam("aid") Long advertisementId) {
        if (!IdUtils.validate(siteId) || !IdUtils.validate(advertisementId)) {
            log.warn("Invalid sid/aid: sid = {}, aid = {}", siteId, advertisementId);
            return;
        }
        StatEvent evt = new StatEvent();
        evt.setType(AdClickStatEventHandler.TYPE);
        ObjectNode objectNode = JsonUtils.objectNode();
        objectNode.put("sid", siteId);
        objectNode.put("aid", advertisementId);
        evt.setData(objectNode);
        evt.setEvtTime(LocalDateTime.now());
        evt.fillRequestData(ServletUtils.getRequest());
        statEventService.dealStatEvent(evt);
    }

    @GetMapping("/view")
    @Operation(summary = "广告浏览")
    public void adView(@RequestParam("sid") Long siteId, @RequestParam("aid") Long advertisementId) {
        if (!IdUtils.validate(siteId) || !IdUtils.validate(advertisementId)) {
            log.warn("Invalid sid/aid: sid = {}, aid = {}", siteId, advertisementId);
            return;
        }
        StatEvent evt = new StatEvent();
        evt.setType(AdViewStatEventHandler.TYPE);
        ObjectNode objectNode = JsonUtils.objectNode();
        objectNode.put("sid", siteId);
        objectNode.put("aid", advertisementId);
        evt.setData(objectNode);
        evt.setEvtTime(LocalDateTime.now());
        evt.fillRequestData(ServletUtils.getRequest());
        statEventService.dealStatEvent(evt);
    }
}
