package cn.iocoder.yudao.module.search.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 索引模型新增/修改 Request VO")
@Data
public class SearchIndexModelSaveReqVO {

    @Schema(description = "模型主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "13241")
    private Long id;

    @Schema(description = "模型名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "模型名称不能为空")
    private String name;

    @Schema(description = "模型唯一标识编码，索引名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型唯一标识编码，索引名不能为空")
    private String code;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}