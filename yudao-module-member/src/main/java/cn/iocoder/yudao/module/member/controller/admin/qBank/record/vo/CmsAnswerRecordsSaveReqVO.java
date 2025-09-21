package cn.iocoder.yudao.module.member.controller.admin.qBank.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户答题记录新增/修改 Request VO")
@Data
public class CmsAnswerRecordsSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10730")
    private Long id;

    @Schema(description = "用户唯一id", requiredMode = Schema.RequiredMode.REQUIRED, example = "21169")
    @NotEmpty(message = "用户唯一id不能为空")
    private String uid;

    @Schema(description = "所属题目ID", example = "9195")
    private Long questionId;

    @Schema(description = "用户的答案")
    private String userAnswer;

    @Schema(description = "是否正确", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否正确不能为空")
    private Boolean correct;

    @Schema(description = "得分")
    private Double score;

}