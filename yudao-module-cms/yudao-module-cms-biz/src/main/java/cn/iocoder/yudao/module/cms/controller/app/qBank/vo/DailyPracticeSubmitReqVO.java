package cn.iocoder.yudao.module.cms.controller.app.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * APP - 每日一练提交请求 VO
 *
 * @author Lilia
 */
@Schema(description = "APP - 每日一练提交请求 VO")
@Data
public class DailyPracticeSubmitReqVO {

    @Schema(description = "科目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "科目ID不能为空")
    private Long subjectId;

    @Schema(description = "做题数量（5/10/15/20）", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "做题数量不能为空")
    private Integer amount;

    @Schema(description = "答题列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "答题列表不能为空")
    private List<QuestionAnswer> answers;

    @Schema(description = "总用时（秒）", requiredMode = Schema.RequiredMode.REQUIRED, example = "600")
    @NotNull(message = "总用时不能为空")
    private Long duration;

    /**
     * 单题答题信息
     */
    @Schema(description = "单题答题信息")
    @Data
    public static class QuestionAnswer {

        @Schema(description = "题目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
        @NotNull(message = "题目ID不能为空")
        private Long questionId;

        @Schema(description = "用户答案", example = "A")
        private String userAnswer;

        @Schema(description = "单题用时（秒）", example = "30")
        private Long duration;
    }
}
