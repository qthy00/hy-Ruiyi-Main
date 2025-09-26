package cn.iocoder.yudao.module.activation.controller.admin.rule.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 激活码规则配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationRuleRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28924")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "套餐名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("套餐名")
    private String name;

    @Schema(description = "对应工具ID，可为空，表示通用", example = "29931")
    @ExcelProperty("对应工具ID，可为空，表示通用")
    private List<Long> dataIds;

    @Schema(description = "套餐类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("套餐类型")
    private String purpose;

    @Schema(description = "规则描述/备注", example = "随便")
    @ExcelProperty("规则描述/备注")
    private String description;

    @Schema(description = "激活码单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "32674")
    @ExcelProperty("激活码单价")
    private Integer price;

    @Schema(description = "押金比例(%)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("押金比例(%)")
    private Integer depositRatio;

    @Schema(description = "生成数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "15213")
    @ExcelProperty("生成数量")
    private Integer generateCount;

    @Schema(description = "有效天数（相对有效期）")
    @ExcelProperty("有效天数（相对有效期）")
    private Integer validDays;

    @Schema(description = "有效期（绝对有效期）")
    @ExcelProperty("有效期（绝对有效期）")
    private LocalDateTime[] validTime;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
