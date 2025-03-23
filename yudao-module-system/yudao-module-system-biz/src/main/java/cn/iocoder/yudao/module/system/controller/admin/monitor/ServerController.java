package cn.iocoder.yudao.module.system.controller.admin.monitor;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.module.system.controller.admin.monitor.vo.AppInfo;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 17:34
 **/
@Tag(name = "管理后台 - 服务器监控")
@RestController
@RequestMapping("/monitor/server")
@Validated
@RequiredArgsConstructor
public class ServerController {

    @GetMapping("/dashboard")
    public CommonResult<?> getDashboardInfo() {
        DashboardServerData server = new DashboardServerData();
        server.setStartTime(DateUtils.parseDateToStr(DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, DateUtils.getServerStartDate()));
        server.setRunTime(DateUtils.getDatePoor(DateUtils.getNowDate(), DateUtils.getServerStartDate()));
        return success(server);
    }

    @Getter
    @Setter
    static class DashboardServerData {

        private String startTime;

        private String runTime;
    }
}
