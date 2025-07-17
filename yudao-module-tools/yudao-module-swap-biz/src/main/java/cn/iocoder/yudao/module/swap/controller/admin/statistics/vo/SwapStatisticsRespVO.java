package cn.iocoder.yudao.module.swap.controller.admin.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - Swap交易统计 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SwapStatisticsRespVO {

    @Schema(description = "编号，主键自增", requiredMode = Schema.RequiredMode.REQUIRED, example = "29102")
    @ExcelProperty("编号，主键自增")
    private Long id;

    @Schema(description = "统计日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("统计日期")
    private LocalDateTime time;

    @Schema(description = "创建订单数", requiredMode = Schema.RequiredMode.REQUIRED, example = "27810")
    @ExcelProperty("创建订单数")
    private Integer orderCreateCount;

    @Schema(description = "总支付金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "30942")
    @ExcelProperty("总支付金额，单位：分")
    private Integer orderPayPrice;

    @Schema(description = "退款订单数", requiredMode = Schema.RequiredMode.REQUIRED, example = "8973")
    @ExcelProperty("退款订单数")
    private Integer afterSaleCount;

    @Schema(description = "总退款金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "12568")
    @ExcelProperty("总退款金额，单位：分")
    private Integer afterSaleRefundPrice;

    @Schema(description = "总支付金额（余额），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "9740")
    @ExcelProperty("总支付金额（余额），单位：分")
    private Integer walletPayPrice;

    @Schema(description = "充值订单数", requiredMode = Schema.RequiredMode.REQUIRED, example = "3667")
    @ExcelProperty("充值订单数")
    private Integer rechargePayCount;

    @Schema(description = "充值金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "4776")
    @ExcelProperty("充值金额，单位：分")
    private Integer rechargePayPrice;

    @Schema(description = "充值退款订单数", requiredMode = Schema.RequiredMode.REQUIRED, example = "8352")
    @ExcelProperty("充值退款订单数")
    private Integer rechargeRefundCount;

    @Schema(description = "充值退款金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "15209")
    @ExcelProperty("充值退款金额，单位：分")
    private Integer rechargeRefundPrice;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}