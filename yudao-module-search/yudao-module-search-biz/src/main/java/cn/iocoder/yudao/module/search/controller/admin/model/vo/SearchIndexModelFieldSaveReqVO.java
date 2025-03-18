package cn.iocoder.yudao.module.search.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 索引模型字段新增/修改 Request VO")
@Data
public class SearchIndexModelFieldSaveReqVO {

    @Schema(description = "模型字段ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10789")
    private Long id;

    @Schema(description = "所属模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5441")
    @NotNull(message = "所属模型ID不能为空")
    private Long modelId;

    @Schema(description = "字段标签", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "字段标签不能为空")
    private String fieldLabel;

    @Schema(description = "字段名", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "字段名不能为空")
    private String fieldName;

    @Schema(description = "是否主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "是否主键不能为空")
    private String primaryKey;

    @Schema(description = "字段类型", example = "2")
    private String fieldType;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}