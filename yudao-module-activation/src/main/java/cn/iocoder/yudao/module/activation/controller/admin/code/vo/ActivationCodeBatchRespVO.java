package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.framework.excel.core.convert.ListToStringConverter;
import cn.iocoder.yudao.framework.excel.core.convert.MoneyConvert;
import cn.iocoder.yudao.module.system.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 激活码批次 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationCodeBatchRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "26401")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "批次名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("批次名称")
    private String name;

    @Schema(description = "关联商品", example = "29931")
    @ExcelProperty(value = "关联商品", converter = ListToStringConverter.class)
    private List<String> dataNames;

    @Schema(description = "批次描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    @ExcelProperty("批次描述")
    private String description;

    @Schema(description = "生成的激活码数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("生成的激活码数量")
    private Integer quantity;

    @Schema(description = "已生成数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer generatedQuantity;

    @Schema(description = "已销售数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已销售数量")
    private Integer soldQuantity;

    @Schema(description = "已激活数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已激活数量")
    private Integer activatedQuantity;

    @Schema(description = "单个激活码价格", requiredMode = Schema.RequiredMode.REQUIRED, example = "3749")
    @ExcelProperty(value = "激活码价格（元/个）", converter = MoneyConvert.class)
    private Integer price;

    @Schema(description = "失效时间")
    @ExcelProperty("失效时间")
    private LocalDateTime validTo;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

}
