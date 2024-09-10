package cn.iocoder.yudao.module.statistic.controller.admin.statistic.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用户答题统计分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsExamStatisticPageReqVO extends PageParam {

    @Schema(description = "用户唯一id", example = "20437")
    private String uid;

    @Schema(description = "总做题数量")
    private Integer totalQuestions;

    @Schema(description = "答对的题目数量")
    private Integer correctQuestions;

    @Schema(description = "正确率")
    private Double accuracy;

    @Schema(description = "平均得分")
    private Double averageScore;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}