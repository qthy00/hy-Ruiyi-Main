package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Lilia
 * @Description 考点练习响应VO
 * @date 2024-09-10 11:19
 **/
@Data
@Schema(description = "用户 APP - CMS考点练习 Response VO")
public class QuestionWithAnswerVO extends AppQuestionVO{

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "考点")
    private String point;

    @Schema(description = "用户答案")
    private String userAnswer;

    @Schema(description = "是否正确")
    private Integer isCorrect;

    @Schema(description = "用户得分")
    private BigDecimal userScore;

}
