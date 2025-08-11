package cn.iocoder.yudao.module.member.controller.admin.settings.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 会员设置配置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MemberSettingsPageReqVO extends PageParam {

    @Schema(description = "用户ID", example = "24558")
    private Long userId;

    @Schema(description = "是否启用通知")
    private Boolean enabled;

    @Schema(description = "是否接收系统通知")
    private Boolean systemNotify;

    @Schema(description = "是否接收服务通知")
    private Boolean serviceNotify;

    @Schema(description = "是否接收活动通知")
    private Boolean activityNotify;

    @Schema(description = "是否通过邮件通知")
    private Boolean viaEmail;

    @Schema(description = "是否通过短信通知")
    private Boolean viaSms;

    @Schema(description = "是否站内通知")
    private Boolean viaSite;

    @Schema(description = "是否开启个性化推荐")
    private Boolean recommendation;

    @Schema(description = "是否开启数据共享")
    private Boolean dataSharing;

    @Schema(description = "是否开启位置追踪")
    private Boolean locationTracking;

    @Schema(description = "是否开启行为分析")
    private Boolean behaviouralAnalysis;

    @Schema(description = "个人信息可见性")
    private Map<String, Boolean> infoVisibility;

    @Schema(description = "动态内容可见性")
    private Map<String, Boolean> activityVisibility;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}