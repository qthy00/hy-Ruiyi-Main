package cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper.vo;

import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.QuestionWithAnswerVO;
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
public class AppPaperReportDetailRespVO {

    @Schema(description = "题目类型")
    private Integer type;

    @Schema(description = "题目类型")
    private String typeName;

    @Schema(description = "题目数量")
    private Integer total;

    @Schema(description = "题型单题分值")
    private BigDecimal score;

    @Schema(description = "题目列表")
    private List<AppQuestionWithAnswerVO> questions;




    @Data
    @Schema(description = "题目列表")
    public static class AppQuestionWithAnswerVO extends QuestionWithAnswerVO {

        @Schema(description = "子题目列表")
        private List<QuestionWithAnswerVO> questionList;

    }
}


