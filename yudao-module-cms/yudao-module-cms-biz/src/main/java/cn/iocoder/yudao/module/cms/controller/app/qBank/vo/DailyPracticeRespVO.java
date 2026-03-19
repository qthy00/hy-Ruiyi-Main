package cn.iocoder.yudao.module.cms.controller.app.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * APP - 每日一练响应 VO
 *
 * @author Lilia
 */
@Schema(description = "APP - 每日一练响应 VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyPracticeRespVO {

    @Schema(description = "今日是否已完成", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean hasCompleted;

    @Schema(description = "每日一练题目列表")
    private List<AppCmsQuestionRespVO> list;

    @Schema(description = "每日一练题目数量")
    private Integer total;

}
