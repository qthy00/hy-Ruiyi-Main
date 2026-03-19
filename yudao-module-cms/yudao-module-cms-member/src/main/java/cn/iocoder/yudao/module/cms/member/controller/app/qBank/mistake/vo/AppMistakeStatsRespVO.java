package cn.iocoder.yudao.module.cms.member.controller.app.qBank.mistake.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Lilia
 * @Description 考试信息
 * @date 2024-06-16 15:30
 **/
@Data
@Schema(description = "用户 APP - 考试报告 Response VO")
public class AppMistakeStatsRespVO {

    @Schema(description = "总错题数")
    private Long totalCount;

    @Schema(description = "较上周增加或减少")
    private Long countDiff;

    @Schema(description = "已掌握题数")
    private Long masteredCount;

    @Schema(description = "掌握率（%）")
    private BigDecimal masteredRate;

    @Schema(description = "较上周提升/降低（%）")
    private BigDecimal masteredRateDiff;

    @Schema(description = "正确率（%）")
    private BigDecimal accuracy;

    @Schema(description = "较上周提升/降低（%）")
    private BigDecimal accuracyDiff;

    @Schema(description = "按题型统计")
    private List<QuestionTypeStat> typeStats;

    @Data
    @Schema(description = "按题型统计")
    public static class QuestionTypeStat {

        @Schema(description = "题目类型")
        private Integer questionType;

        @Schema(description = "题数")
        private Integer count;

        @Schema(description = "百分比")
        private BigDecimal percentage;
    }
}


