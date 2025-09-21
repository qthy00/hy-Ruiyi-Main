package cn.iocoder.yudao.module.member.controller.admin.qBank.paper.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 存储用户的交卷情况分页 Request VO")
@Data
public class MemberPaperPageReqVO extends PageParam {

    @Schema(description = "用户ID", example = "32093")
    private Long userId;

    @Schema(description = "试卷ID", example = "15591")
    private Long paperId;

    @Schema(description = "开考时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] startTime;

    @Schema(description = "交卷时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] submitTime;

    @Schema(description = "得分")
    private Integer score;

    @Schema(description = "状态（0=未交卷，1=已交卷，2=批改中，3=已批改）", example = "1")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}