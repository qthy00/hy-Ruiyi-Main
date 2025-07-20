package cn.iocoder.yudao.module.member.controller.admin.tool.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用户工具访问记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MemberToolAccessPageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "20719")
    private Long siteId;

    @Schema(description = "用户ID", example = "6307")
    private Long userId;

    @Schema(description = "工具ID", example = "5015")
    private Long toolId;

    @Schema(description = "权限类型：lifetime, subscription, count, trial", example = "2")
    private String accessType;

    @Schema(description = "剩余次数")
    private Integer remainingUses;

    @Schema(description = "到期时间")
    private LocalDateTime expiredAt;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}