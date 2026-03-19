package cn.iocoder.yudao.module.cms.controller.admin.paper.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 试卷分页 Request VO")
@Data
public class CmsExamPaperPageReqVO extends PageParam {

    @Schema(description = "试卷标题")
    private String title;

    @Schema(description = "试卷描述", example = "你猜")
    private String description;

    @Schema(description = "试卷总分")
    private BigDecimal totalScore;

    @Schema(description = "试卷总题数")
    private Short totalQuestions;

    @Schema(description = "考试限时（单位：分钟）")
    private Short durationMinutes;

    @Schema(description = "试卷难度：1 = 易，2 = 中，3 = 难")
    private Integer difficulty;

    @Schema(description = "是否发布：0=已发布，1=未发布（未发布试卷用户不可见）")
    private Boolean isPublished;

    @Schema(description = "创建人（系统=0，用户自定义时存用户ID）", example = "22309")
    private Long userId;

    @Schema(description = "试卷类型（1=模拟卷，2=正式考试，3=练习卷）", example = "1")
    private Integer type;

    @Schema(description = "状态（1=可用，0=停用）", example = "2")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}