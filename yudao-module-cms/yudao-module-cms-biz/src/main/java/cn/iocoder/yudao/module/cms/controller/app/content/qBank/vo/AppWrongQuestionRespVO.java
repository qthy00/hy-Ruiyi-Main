package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description 考点练习响应VO
 * @date 2024-09-10 11:19
 **/
@Data
@Schema(description = "用户 APP - 错题练习 Response VO")
public class AppWrongQuestionRespVO {


    @Schema(description = "题目ID")
    private Long id;

    @Schema(description = "题目类型")
    private Integer type;

    @Schema(description = "题目困难")
    private Integer difficulty;

    @Schema(description = "题干")
    private String content;

    @Schema(description = "错误次数")
    private Integer mistakeCount;

    @Schema(description = "最后一次时间")
    private LocalDateTime lastReviewTime;

}
