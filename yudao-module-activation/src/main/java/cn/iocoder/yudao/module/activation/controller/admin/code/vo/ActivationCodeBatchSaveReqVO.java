package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 激活码批次新增/修改 Request VO")
@Data
public class ActivationCodeBatchSaveReqVO {

    @Schema(description = "套餐ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "9887")
    @NotNull(message = "套餐ID不能为空")
    private Long ruleId;

    @Schema(description = "批次名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "批次名称不能为空")
    private String name;

    @Schema(description = "批次描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    private String description;

    @Schema(description = "生成的激活码数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "生成的激活码数量不能为空")
    @Min(value = 1, message = "生成数量最小值为 1")
    @Max(value = 100, message = "生成数量最大值为 100")
    private Integer quantity;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态")
    private Integer status;

}