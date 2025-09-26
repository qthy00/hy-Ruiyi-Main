package cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/9/26 15:18
 **/
@Data
@Schema(description = "用户 APP - CMS考点练习答案 Response VO")
public class AppQuestionAnswerRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "考点")
    private String point;

}
