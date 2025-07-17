package cn.iocoder.yudao.module.swap.controller.admin.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - Swap交易统计新增/修改 Request VO")
@Data
public class SwapStatisticsSaveReqVO {

    @Schema(description = "编号，主键自增", requiredMode = Schema.RequiredMode.REQUIRED, example = "29102")
    private Long id;

    @Schema(description = "统计日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "统计日期不能为空")
    private LocalDateTime time;

    @Schema(description = "创建订单数", requiredMode = Schema.RequiredMode.REQUIRED, example = "27810")
    @NotNull(message = "创建订单数不能为空")
    private Integer orderCreateCount;

    @Schema(description = "总支付金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "30942")
    @NotNull(message = "总支付金额，单位：分不能为空")
    private Integer orderPayPrice;

    @Schema(description = "退款订单数", requiredMode = Schema.RequiredMode.REQUIRED, example = "8973")
    @NotNull(message = "退款订单数不能为空")
    private Integer afterSaleCount;

    @Schema(description = "总退款金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "12568")
    @NotNull(message = "总退款金额，单位：分不能为空")
    private Integer afterSaleRefundPrice;

    @Schema(description = "总支付金额（余额），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "9740")
    @NotNull(message = "总支付金额（余额），单位：分不能为空")
    private Integer walletPayPrice;

    @Schema(description = "充值订单数", requiredMode = Schema.RequiredMode.REQUIRED, example = "3667")
    @NotNull(message = "充值订单数不能为空")
    private Integer rechargePayCount;

    @Schema(description = "充值金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "4776")
    @NotNull(message = "充值金额，单位：分不能为空")
    private Integer rechargePayPrice;

    @Schema(description = "充值退款订单数", requiredMode = Schema.RequiredMode.REQUIRED, example = "8352")
    @NotNull(message = "充值退款订单数不能为空")
    private Integer rechargeRefundCount;

    @Schema(description = "充值退款金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "15209")
    @NotNull(message = "充值退款金额，单位：分不能为空")
    private Integer rechargeRefundPrice;

}