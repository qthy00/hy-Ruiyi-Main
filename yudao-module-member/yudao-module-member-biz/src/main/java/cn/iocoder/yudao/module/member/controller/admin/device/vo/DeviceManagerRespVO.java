package cn.iocoder.yudao.module.member.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户登录设备 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DeviceManagerRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12930")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "所属用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23507")
    @ExcelProperty("所属用户ID")
    private Long userId;

    @Schema(description = "唯一设备标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "13947")
    @ExcelProperty("唯一设备标识")
    private String deviceId;

    @Schema(description = "UA 字符串", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("UA 字符串")
    private String userAgent;

    @Schema(description = "操作系统", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("操作系统")
    private String os;

    @Schema(description = "浏览器", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("浏览器")
    private String browser;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP地址")
    private String ip;

    @Schema(description = "地区", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("地区")
    private String area;

    @Schema(description = "是否信任设备", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否信任设备")
    private Boolean trusted;

    @Schema(description = "最近登录时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("最近登录时间")
    private LocalDateTime loginTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private String icon;



}