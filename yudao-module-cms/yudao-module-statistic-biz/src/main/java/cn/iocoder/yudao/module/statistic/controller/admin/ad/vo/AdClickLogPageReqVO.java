package cn.iocoder.yudao.module.statistic.controller.admin.ad.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 广告点击日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AdClickLogPageReqVO extends PageParam {

    @Schema(description = "所属站点ID", example = "3460")
    private Long siteId;

    @Schema(description = "广告ID", example = "30178")
    private Long adId;

    @Schema(description = "请求域")
    private String host;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "IP所属地区")
    private String address;

    @Schema(description = "来源地址")
    private String referer;

    @Schema(description = "浏览器类型")
    private String browser;

    @Schema(description = "UserAgent")
    private String userAgent;

    @Schema(description = "操作系统")
    private String os;

    @Schema(description = "设备类型", example = "2")
    private String deviceType;

    @Schema(description = "语言")
    private String locale;

    @Schema(description = "事件发生时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] evtTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}