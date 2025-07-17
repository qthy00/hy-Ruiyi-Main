package cn.iocoder.yudao.module.swap.controller.admin.statistics.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - Swap交易统计分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SwapStatisticsPageReqVO extends PageParam {

    @Schema(description = "统计日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] time;

    @Schema(description = "创建订单数", example = "27810")
    private Integer orderCreateCount;

    @Schema(description = "总支付金额，单位：分", example = "30942")
    private Integer orderPayPrice;

    @Schema(description = "退款订单数", example = "8973")
    private Integer afterSaleCount;

    @Schema(description = "总退款金额，单位：分", example = "12568")
    private Integer afterSaleRefundPrice;

    @Schema(description = "总支付金额（余额），单位：分", example = "9740")
    private Integer walletPayPrice;

    @Schema(description = "充值订单数", example = "3667")
    private Integer rechargePayCount;

    @Schema(description = "充值金额，单位：分", example = "4776")
    private Integer rechargePayPrice;

    @Schema(description = "充值退款订单数", example = "8352")
    private Integer rechargeRefundCount;

    @Schema(description = "充值退款金额，单位：分", example = "15209")
    private Integer rechargeRefundPrice;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}