package cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-13 23:53
 **/
@Schema(description = "APP - 用户统计信息 Request VO")
@Data
public class AppAnswerStatsReqVO {


    @Schema(description = "总题数")
    private Integer totalQuestions;

    @Schema(description = "已做题数")
    private Integer submittedCount;

    @Schema(description = "正确题数")
    private Integer correctCount;

    @Schema(description = "总用时")
    private Integer totalTime;

    @Schema(description = "答题时间")
    private LocalDateTime finishTime;


}
