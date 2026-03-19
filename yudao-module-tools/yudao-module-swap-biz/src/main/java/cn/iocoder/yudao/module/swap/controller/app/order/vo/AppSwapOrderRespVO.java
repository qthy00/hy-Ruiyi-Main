package cn.iocoder.yudao.module.swap.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户APP - Swap交易订单 Response VO")
@Data
public class AppSwapOrderRespVO {

    @Schema(description = "索引ID")
    private Long id;

    @Schema(description = "支付订单ID")
    private Long payOrderId;

    @Schema(description = "订单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String no;

    @Schema(description = "工具LOGO")
    private String itemLogo;

    @Schema(description = "工具名称")
    private String itemName;

    @Schema(description = "工具描述")
    private String itemDescription;

    @Schema(description = "应付金额（总），单位：分")
    private Integer payPrice;

    @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}