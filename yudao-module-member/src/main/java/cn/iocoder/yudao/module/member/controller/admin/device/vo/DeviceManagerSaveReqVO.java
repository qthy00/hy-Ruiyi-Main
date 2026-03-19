package cn.iocoder.yudao.module.member.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 用户登录设备新增/修改 Request VO")
@Data
public class DeviceManagerSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12930")
    private Long id;

    @Schema(description = "所属用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23507")
    @NotNull(message = "所属用户ID不能为空")
    private Long userId;

    @Schema(description = "唯一设备标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "13947")
    @NotEmpty(message = "唯一设备标识不能为空")
    private String deviceId;

    @Schema(description = "UA 字符串", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "UA 字符串不能为空")
    private String userAgent;

    @Schema(description = "操作系统", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "操作系统不能为空")
    private String os;

    @Schema(description = "浏览器", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "浏览器不能为空")
    private String browser;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "IP地址不能为空")
    private String ip;

    @Schema(description = "是否信任设备", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否信任设备不能为空")
    private Boolean trusted;

    @Schema(description = "最近登录时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "最近登录时间不能为空")
    private LocalDateTime loginTime;

}