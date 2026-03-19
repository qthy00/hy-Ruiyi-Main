package cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-13 23:53
 **/
@Schema(description = "APP - 用户答题记录新增 Request VO")
@Data
public class AppAnswerRecordsSaveReqVO {


    @Schema(description = "用户ID")
    private Long userId;

    @NotNull(message = "工具ID")
    private Long toolId;

    @NotNull(message = "栏目ID")
    private Long categoryId;

    @NotNull(message = "题目信息ID不能为空")
    private Long contentId;

    @NotBlank(message = "答案不能为空")
    private Map<Long, String> userAnswer;

    @Schema(description = "耗时")
    private Integer spendTime;

    @Schema(description = "犹豫次数")
    private Integer hesitationCount;

    @Schema(description = "是否为重复做错题")
    private Integer isRepeat = 0;

    @Schema(description = "答题时间")
    private LocalDateTime answerTime;

    @Schema(description = "题目类型")
    private String typeName;

    @Schema(description = "是否为错题练习")
    private Boolean isMistake;


}
