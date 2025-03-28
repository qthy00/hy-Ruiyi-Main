package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 敏感词新增/修改 Request VO")
@Data
public class CmsSensitiveWordSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "9986")
    private Long id;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "类型不能为空")
    private String type;

    @Schema(description = "词汇", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "词汇不能为空")
    private String word;

    @Schema(description = "替换词", requiredMode = Schema.RequiredMode.REQUIRED)
    private String replaceWord;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    private String remark;

}