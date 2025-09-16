package cn.iocoder.yudao.module.cms.controller.admin.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 试卷新增/修改 Request VO")
@Data
public class CmsExamPaperSaveReqVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "5642")
    private Long id;

    @Schema(description = "试卷标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "试卷标题不能为空")
    private String title;

    @Schema(description = "试卷描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    @NotEmpty(message = "试卷描述不能为空")
    private String description;

    @Schema(description = "试卷总分", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "试卷总分不能为空")
    private BigDecimal totalScore;

    @Schema(description = "试卷总题数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "试卷总题数不能为空")
    private Short totalQuestions;

    @Schema(description = "考试限时（单位：分钟）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "考试限时（单位：分钟）不能为空")
    private Short durationMinutes;

    @Schema(description = "试卷难度：1 = 易，2 = 中，3 = 难", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "试卷难度：1 = 易，2 = 中，3 = 难不能为空")
    private Integer difficulty;

    @Schema(description = "是否发布：0=已发布，1=未发布（未发布试卷用户不可见）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否发布：0=已发布，1=未发布（未发布试卷用户不可见）不能为空")
    private Boolean isPublished;

    @Schema(description = "创建人（系统=0，用户自定义时存用户ID）", example = "22309")
    private Long userId;

    @Schema(description = "试卷类型（1=模拟卷，2=正式考试，3=练习卷）", example = "1")
    private Integer type;

    @Schema(description = "状态（1=可用，0=停用）", example = "2")
    private Integer status;

}