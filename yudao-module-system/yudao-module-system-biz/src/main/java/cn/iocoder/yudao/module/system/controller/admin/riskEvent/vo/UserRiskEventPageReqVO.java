package cn.iocoder.yudao.module.system.controller.admin.riskEvent.vo;

import cn.iocoder.yudao.module.system.enums.riskEvent.UserRiskTypeEnum;
import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用户风险行为分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class UserRiskEventPageReqVO extends PageParam {

    @Schema(description = "所属用户ID", example = "25655")
    private Long userId;

    @Schema(description = "用户类型", example = "1")
    private Integer userType;

    @Schema(description = "风险行为类型", example = "2")
    private UserRiskTypeEnum riskType;

    @Schema(description = "详细描述", example = "你猜")
    private String description;

    @Schema(description = "风险等级")
    private Integer riskLevel;

    @Schema(description = "来源 IP地址")
    private String ip;

    @Schema(description = "UA字符串")
    private String userAgent;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}