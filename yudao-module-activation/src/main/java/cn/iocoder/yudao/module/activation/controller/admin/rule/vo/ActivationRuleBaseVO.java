package cn.iocoder.yudao.module.activation.controller.admin.rule.vo;

import cn.idev.excel.annotation.ExcelProperty;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeArrayConverter;
import cn.iocoder.yudao.framework.excel.core.convert.MoneyConvert;
import cn.iocoder.yudao.module.system.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 激活码规则精简列表 Response VO")
@Data
public class ActivationRuleBaseVO {

    @Schema(description = "索引ID")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "套餐名")
    @ExcelProperty("套餐名")
    private String name;

    @Schema(description = "套餐类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("套餐类型")
    private String purpose;

    @Schema(description = "规则描述/备注", example = "随便")
    @ExcelProperty("规则描述/备注")
    private String description;

    @Schema(description = "激活码单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "32674")
    @ExcelProperty(value = "激活码单价(元)", converter = MoneyConvert.class)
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
    @ExcelProperty(value = "有效期（绝对有效期）", converter = LocalDateTimeArrayConverter.class)
    private LocalDateTime[] validTime;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
