package cn.iocoder.yudao.module.member.controller.admin.qBank.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户试卷答题新增/修改 Request VO")
@Data
public class MemberPaperAnswerSaveReqVO {

    @Schema(description = "用户试卷ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1406")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19482")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "用户试卷ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23284")
    @NotNull(message = "用户试卷ID不能为空")
    private Long paperId;

    @Schema(description = "题目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12650")
    @NotNull(message = "题目ID不能为空")
    private Long questionId;

    @Schema(description = "用户答案")
    private String userAnswer;

    @Schema(description = "是否正确（0=错，1=对，NULL=待批改）")
    private Integer isCorrect;

    @Schema(description = "得分")
    private Integer score;

    @Schema(description = "答题用时（秒）")
    private Integer spendTime;

}