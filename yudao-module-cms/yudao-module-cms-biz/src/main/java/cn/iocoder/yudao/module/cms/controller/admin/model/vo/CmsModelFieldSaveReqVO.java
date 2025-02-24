package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import cn.iocoder.yudao.module.cms.dal.dto.FieldOptions;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 内容模型字段新增/修改 Request VO")
@Data
public class CmsModelFieldSaveReqVO {

    @Schema(description = "模型字段ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18311")
    private Long id;

    @Schema(description = "所属模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16640")
    @NotNull(message = "所属模型ID不能为空")
    private Long modelId;

    @Schema(description = "字段名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "字段名称不能为空")
    private String name;

    @Schema(description = "字段编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "字段唯一标识编码不能为空")
    private String code;

    @Schema(description = "控件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "控件类型不能为空")
    private String controlType;

    @Schema(description = "对应数据库表字段类型", example = "1")
    private String fieldType;

    @Schema(description = "可选项配置")
    private FieldOptions options;

    @Schema(description = "默认值")
    private String defaultValue;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "排序字段")
    private Long sortFlag;

    @Schema(description = "校验规则")
    private List<Map<String, Object>> validations;

}