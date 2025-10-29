package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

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
@Schema(description = "用户 APP - 考试信息 Response VO")
public class AppExamPaperRespVO {

    @Schema(description = "试卷ID")
    private Long paperId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "总分")
    private BigDecimal totalScore;

    @Schema(description = "考试时长")
    private Integer durationMinutes;

    @Schema(description = "考试题目")
    private List<QuestionDTO> questions;


    @Data
    public static class QuestionDTO extends AppQuestionVO{

        @Schema(description = "子问题")
        private List<AppQuestionVO> questionList;
    }
}


