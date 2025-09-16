package cn.iocoder.yudao.module.cms.controller.admin.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 试卷 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsExamPaperRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "5642")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "试卷标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("试卷标题")
    private String title;

    @Schema(description = "试卷描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    @ExcelProperty("试卷描述")
    private String description;

    @Schema(description = "试卷总分", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("试卷总分")
    private BigDecimal totalScore;

    @Schema(description = "试卷总题数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("试卷总题数")
    private Short totalQuestions;

    @Schema(description = "考试限时（单位：分钟）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("考试限时（单位：分钟）")
    private Short durationMinutes;

    @Schema(description = "试卷难度：1 = 易，2 = 中，3 = 难", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("试卷难度：1 = 易，2 = 中，3 = 难")
    private Integer difficulty;

    @Schema(description = "是否发布：0=已发布，1=未发布（未发布试卷用户不可见）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否发布：0=已发布，1=未发布（未发布试卷用户不可见）")
    private Boolean isPublished;

    @Schema(description = "创建人（系统=0，用户自定义时存用户ID）", example = "22309")
    @ExcelProperty("创建人（系统=0，用户自定义时存用户ID）")
    private Long userId;

    @Schema(description = "试卷类型（1=模拟卷，2=正式考试，3=练习卷）", example = "1")
    @ExcelProperty("试卷类型（1=模拟卷，2=正式考试，3=练习卷）")
    private Integer type;

    @Schema(description = "状态（1=可用，0=停用）", example = "2")
    @ExcelProperty("状态（1=可用，0=停用）")
    private Integer status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}