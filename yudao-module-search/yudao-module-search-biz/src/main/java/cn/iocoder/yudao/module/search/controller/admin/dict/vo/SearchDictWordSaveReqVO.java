package cn.iocoder.yudao.module.search.controller.admin.dict.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 自定义词词库新增/修改 Request VO")
@Data
public class SearchDictWordSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30877")
    private Long id;

    @Schema(description = "类型（WORD,STOP）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "类型（WORD,STOP）不能为空")
    private String wordType;

    @Schema(description = "自定义词", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "自定义词不能为空")
    private String word;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}