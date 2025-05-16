package cn.iocoder.yudao.module.member.controller.admin.deletion.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 会员注销日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MemberDeletionPageReqVO extends PageParam {

    @Schema(description = "用户ID", example = "4978")
    private String userId;

    @Schema(description = "注销时间")
    private LocalDateTime deletedAt;

    @Schema(description = "注销原因", example = "不对")
    private Integer reason;

    @Schema(description = "补充说明", example = "你猜")
    private String remark;

    @Schema(description = "IP")
    private String ip;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}