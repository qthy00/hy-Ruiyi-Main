package cn.iocoder.yudao.module.statistic.controller.app.stat;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnRespVO;
import cn.iocoder.yudao.module.stat.core.StatEvent;
import cn.iocoder.yudao.module.stat.service.impl.StatEventService;
import cn.iocoder.yudao.module.statistic.handler.PageViewStatEventHandler;
import cn.iocoder.yudao.module.statistic.handler.ToolUsageStatEventHandler;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 03:25
 **/
@Tag(name = "用户 APP - 统计数据")
@RestController
@RequestMapping("/cms/stat")
@RequiredArgsConstructor
public class CmsStatApiController {


    private final StatEventService statEventService;

    @PermitAll
    @GetMapping("/visit")
    @Operation(summary = "网站访问统计")
    public CommonResult<Boolean> visitSite(
            @RequestParam(value = "cid", required = false, defaultValue = "0") Long catalogId,
            @RequestParam(value = "id", required = false, defaultValue = "0") Long contentId,
            @RequestParam(value = "h", required = false) String host,
            @RequestParam(value = "p", required = false) String path) {
        Long siteId = ServletUtils.getCurrentSite();
        StatEvent evt = new StatEvent();
        evt.setType(PageViewStatEventHandler.TYPE);
        ObjectNode objectNode = JsonUtils.objectNode();
        objectNode.put("sid", siteId);
        objectNode.put("cid", catalogId);
        objectNode.put("id", contentId);
        evt.setData(objectNode);
        evt.setEvtTime(LocalDateTime.now());
        evt.fillRequestData(ServletUtils.getRequest());
        evt.getRequestData().setHost(host);
        evt.getRequestData().setUri(path);
        statEventService.dealStatEvent(evt);

        return CommonResult.success(true);
    }

    @PermitAll
    @GetMapping("/usage")
    @Operation(summary = "工具使用统计")
    public CommonResult<Boolean> visitSite(
            @RequestParam(value = "id", required = false, defaultValue = "0") Long contentId) {

        StatEvent evt = new StatEvent();
        evt.setType(ToolUsageStatEventHandler.TYPE);
        ObjectNode objectNode = JsonUtils.objectNode();
        objectNode.put("id", contentId);
        evt.setData(objectNode);
        statEventService.dealStatEvent(evt);

        return CommonResult.success(true);
    }
}
