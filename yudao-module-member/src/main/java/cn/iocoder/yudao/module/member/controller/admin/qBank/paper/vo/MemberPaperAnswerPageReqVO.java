package cn.iocoder.yudao.module.member.controller.admin.qBank.paper.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用户试卷答题分页 Request VO")
@Data
public class MemberPaperAnswerPageReqVO extends PageParam {

    @Schema(description = "用户ID", example = "19482")
    private Long userId;

    @Schema(description = "用户试卷ID", example = "23284")
    private Long paperId;

    @Schema(description = "题目ID", example = "12650")
    private Long questionId;

    @Schema(description = "用户答案")
    private String userAnswer;

    @Schema(description = "是否正确（0=错，1=对，NULL=待批改）")
    private Integer isCorrect;

    @Schema(description = "得分")
    private Integer score;

    @Schema(description = "答题用时（秒）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private Integer[] spendTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}