package cn.iocoder.yudao.module.cms.controller.app.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * APP - 每日一练提交响应 VO
 *
 * @author Lilia
 */
@Schema(description = "APP - 每日一练提交响应 VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyPracticeSubmitRespVO {

    @Schema(description = "总题数", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer totalCount;

    @Schema(description = "正确数", requiredMode = Schema.RequiredMode.REQUIRED, example = "8")
    private Integer correctCount;

    @Schema(description = "正确率（百分比）", requiredMode = Schema.RequiredMode.REQUIRED, example = "80.0")
    private Double correctRate;

    @Schema(description = "总用时（秒）", requiredMode = Schema.RequiredMode.REQUIRED, example = "600")
    private Long duration;

    @Schema(description = "每题解析列表")
    private List<QuestionAnalysis> analysisList;

    /**
     * 单题解析信息
     */
    @Schema(description = "单题解析信息")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionAnalysis {

        @Schema(description = "题目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
        private Long questionId;

        @Schema(description = "是否正确", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
        private Boolean isCorrect;

        @Schema(description = "正确答案", example = "A")
        private String correctAnswer;

        @Schema(description = "答案解析", example = "本题考查的是...")
        private String analysis;

        @Schema(description = "用户答案", example = "B")
        private String userAnswer;
    }
}
