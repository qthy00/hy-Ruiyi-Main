package cn.iocoder.yudao.module.member.controller.admin.qBank.mistakes.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 用户错题记录新增/修改 Request VO")
@Data
public class CmsExamMistakesSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "18573")
    private Long id;

    @Schema(description = "用户唯一id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1700")
    @NotEmpty(message = "用户唯一id不能为空")
    private String uid;

    @Schema(description = "错误的题目ID", example = "10742")
    private Long questionId;

    @Schema(description = "错误次数", example = "4108")
    private Integer mistakeCount;

}