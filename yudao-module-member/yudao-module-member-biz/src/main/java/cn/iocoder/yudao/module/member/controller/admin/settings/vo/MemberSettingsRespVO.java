package cn.iocoder.yudao.module.member.controller.admin.settings.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 会员设置配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MemberSettingsRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12402")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "24558")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "是否启用通知", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否启用通知")
    private Boolean enabled;

    @Schema(description = "是否接收系统通知", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否接收系统通知")
    private Boolean systemNotify;

    @Schema(description = "是否接收服务通知", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否接收服务通知")
    private Boolean serviceNotify;

    @Schema(description = "是否接收活动通知", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否接收活动通知")
    private Boolean activityNotify;

    @Schema(description = "是否接收安全通知", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否接收安全通知")
    private Boolean securityNotify;

    @Schema(description = "是否通过邮件通知", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否通过邮件通知")
    private Boolean viaEmail;

    @Schema(description = "是否通过短信通知", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否通过短信通知")
    private Boolean viaSms;

    @Schema(description = "是否站内通知", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否站内通知")
    private Boolean viaSite;

    @Schema(description = "是否开启个性化推荐", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否开启个性化推荐")
    private Boolean recommendation;

    @Schema(description = "是否开启数据共享", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否开启数据共享")
    private Boolean dataSharing;

    @Schema(description = "是否开启位置追踪", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否开启位置追踪")
    private Boolean locationTracking;

    @Schema(description = "是否开启行为分析", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否开启行为分析")
    private Boolean behaviouralAnalysis;

    @Schema(description = "是否开启设备管理", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否开启设备管理")
    private Boolean deviceManagement;

    @Schema(description = "个人信息可见性", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("个人信息可见性")
    private Map<String, Boolean> infoVisibility;

    @Schema(description = "动态内容可见性", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("动态内容可见性")
    private Map<String, Boolean> activityVisibility;


}