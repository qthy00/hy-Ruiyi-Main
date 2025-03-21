package cn.iocoder.yudao.module.stat.controller.app;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.stat.core.StatEvent;
import cn.iocoder.yudao.module.stat.service.impl.StatEventService;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:55
 **/
@Tag(name = "用户 APP - 统计")
@RestController
@RequestMapping("/stat")
@Validated
@RequiredArgsConstructor
public class StatApiController {

    private final StatEventService statEventService;

    @GetMapping("/evt")
    @Operation(summary = "统计API")
    public void statEvent(@RequestParam("t") String type,
                          @RequestParam(required = false) String data) {
        StatEvent evt = new StatEvent();
        evt.setType(type);
        if (StrUtils.isNotEmpty(data)) {
            ObjectNode objectNode = JsonUtils.objectNode();
            StrUtils.splitToMap(data, "&", "=").forEach(objectNode::put);
            evt.setData(objectNode);
        }
        evt.fillRequestData(ServletUtils.getRequest());
        evt.setEvtTime(LocalDateTime.now());

        statEventService.dealStatEvent(evt);
    }
}
