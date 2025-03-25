package cn.iocoder.yudao.module.statistic.controller.admin.ad.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 广告点击日志新增/修改 Request VO")
@Data
public class AdClickLogSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "14938")
    private Long logId;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3460")
    @NotNull(message = "所属站点ID不能为空")
    private Long siteId;

    @Schema(description = "广告ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30178")
    @NotNull(message = "广告ID不能为空")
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
    private LocalDateTime evtTime;

}