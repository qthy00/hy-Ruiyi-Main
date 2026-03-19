package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 激活码生成 Request VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationCodeSaveReqVO {

    @Schema(description = "批次ID")
    @NotNull
    private Long batchId;

    @Schema(description = "订单ID")
    @NotNull
    private Long payOrderId;

    private Long userId;

}
