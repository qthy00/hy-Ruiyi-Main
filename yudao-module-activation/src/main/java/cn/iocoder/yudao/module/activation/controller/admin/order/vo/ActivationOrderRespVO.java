package cn.iocoder.yudao.module.activation.controller.admin.order.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 激活码订单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationOrderRespVO {

    @Schema(description = "订单ID", example = "29931")
    private Long id;

    @Schema(description = "套餐名")
    private String itemName;

    @Schema(description = "支付价格，单位：分")
    private Integer payPrice;

    @Schema(description = "售后状态")
    private Integer refundStatus;

    @Schema(description = "退款金额，单位：分")
    private Integer refundPrice;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime[] createTime;

    @Schema(description = "支付订单编号")
    private Long payOrderId;

    @Schema(description = "支付状态")
    private Boolean payStatus;

    @Schema(description = "订单支付时间")
    private LocalDateTime payTime;
}
