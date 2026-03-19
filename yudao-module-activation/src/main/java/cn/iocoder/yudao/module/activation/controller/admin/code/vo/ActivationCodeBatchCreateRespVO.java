package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 激活码批次创建 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationCodeBatchCreateRespVO {

    @Schema(description = "批次ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "26401")
    @ExcelProperty("批次ID")
    private Long batchId;

    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("订单ID")
    private Long payOrderId;

}
