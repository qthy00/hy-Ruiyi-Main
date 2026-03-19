package cn.iocoder.yudao.module.activation.controller.admin.rule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 激活码规则配置新增/修改 Request VO")
@Data
public class ActivationRuleSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28924")
    private Long id;

    @Schema(description = "套餐名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "套餐名不能为空")
    private String name;

    @Schema(description = "对应商品ID集", example = "29931")
    private List<Long> dataIds;

    @Schema(description = "归属部门ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28924")
    private Long deptId;

    @Schema(description = "套餐类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "套餐类型不能为空")
    private String purpose;

    @Schema(description = "规则描述/备注", example = "随便")
    private String description;

    @Schema(description = "激活码单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "32674")
    @NotNull(message = "激活码单价不能为空")
    private Integer price;

    @Schema(description = "押金比例(%)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "押金比例不能为空")
    private Integer depositRatio;

    @Schema(description = "单次生成的最大数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "15213")
    @NotNull(message = "单次生成的最大数量不能为空")
    private Integer generateCount;

    @Schema(description = "有效天数（相对有效期）")
    private Integer validDays;

    @Schema(description = "有效期（绝对有效期）")
    private LocalDateTime[] validTime;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}