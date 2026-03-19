package cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-10 6:11
 **/
@Schema(description = "APP - 考点练习 Request VO")
@Data
@ToString(callSuper = true)
public class AppSubmitPaperReqVO {

    @Schema(description = "用户ID", example = "29518")
    private Long userId;

    @Schema(description = "试卷ID", example = "29518")
    private Long paperId;

    @Schema(description = "开考时间", example = "29518")
    private LocalDateTime startTime;

    @Schema(description = "交卷时间", example = "29518")
    private LocalDateTime submitTime;

    @Schema(description = "答题信息")
    private List<AnswerDTO> answers;

    @Data
    public static class AnswerDTO {

        @Schema(description = "题目ID", example = "29518")
        private Long questionId;

        @Schema(description = "答案", example = "29518")
        private String answer;

        @Schema(description = "耗时", example = "29518")
        private Integer spendTime;

        @Schema(description = "得分", example = "29518")
        private BigDecimal score;

        private String typeName;
    }
}
