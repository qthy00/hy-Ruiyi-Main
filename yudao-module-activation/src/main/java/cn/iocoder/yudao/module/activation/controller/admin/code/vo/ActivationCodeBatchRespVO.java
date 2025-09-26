package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 激活码批次 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationCodeBatchRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "26401")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "批次编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("批次编号")
    private String batchNo;

    @Schema(description = "关联工具ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "9887")
    @ExcelProperty("关联工具ID")
    private Long toolId;

    @Schema(description = "批次名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("批次名称")
    private String name;

    @Schema(description = "批次描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    @ExcelProperty("批次描述")
    private String description;

    @Schema(description = "生成的激活码数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("生成的激活码数量")
    private Integer quantity;

    @Schema(description = "已生成数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已生成数量")
    private Integer generatedQuantity;

    @Schema(description = "已销售数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已销售数量")
    private Integer soldQuantity;

    @Schema(description = "已激活数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已激活数量")
    private Integer activatedQuantity;

    @Schema(description = "单个激活码价格", requiredMode = Schema.RequiredMode.REQUIRED, example = "3749")
    @ExcelProperty("单个激活码价格")
    private BigDecimal price;

    @Schema(description = "激活码有效期（天）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("激活码有效期（天）")
    private Integer validityDays;

    @Schema(description = "激活码有效期结束时间")
    @ExcelProperty("激活码有效期结束时间")
    private LocalDateTime validTo;

    @Schema(description = "激活码有效期起始时间")
    @ExcelProperty("激活码有效期起始时间")
    private LocalDateTime validFrom;

    @Schema(description = "状态：1=启用，0=禁用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态：1=启用，0=禁用")
    private Boolean status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}