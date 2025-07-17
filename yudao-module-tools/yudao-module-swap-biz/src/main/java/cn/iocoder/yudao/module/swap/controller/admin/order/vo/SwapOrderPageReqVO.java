package cn.iocoder.yudao.module.swap.controller.admin.order.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - Swap交易订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SwapOrderPageReqVO extends PageParam {

    @Schema(description = "订单流水号")
    private String no;

    @Schema(description = "订单类型", example = "1")
    private Integer type;

    @Schema(description = "订单来源终端")
    private Integer terminal;

    @Schema(description = "用户编号", example = "13636")
    private Long userId;

    @Schema(description = "用户 IP")
    private String userIp;

    @Schema(description = "用户备注", example = "你说的对")
    private String userRemark;

    @Schema(description = "订单状态", example = "2")
    private Integer status;

    @Schema(description = "取消类型", example = "2")
    private Integer cancelType;

    @Schema(description = "商家备注", example = "你猜")
    private String remark;

    @Schema(description = "支付订单编号", example = "10517")
    private Long payOrderId;

    @Schema(description = "是否已支付：[0:未支付 1:已经支付过]", example = "2")
    private Boolean payStatus;

    @Schema(description = "订单支付时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] payTime;

    @Schema(description = "支付成功的支付渠道")
    private String payChannelCode;

    @Schema(description = "订单完成时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] finishTime;

    @Schema(description = "订单取消时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] cancelTime;

    @Schema(description = "商品原价（总），单位：分", example = "1006")
    private Integer totalPrice;

    @Schema(description = "订单优惠（总），单位：分", example = "32604")
    private Integer discountPrice;

    @Schema(description = "订单调价（总），单位：分", example = "9451")
    private Integer adjustPrice;

    @Schema(description = "应付金额（总），单位：分", example = "32166")
    private Integer payPrice;

    @Schema(description = "发货时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] deliveryTime;

    @Schema(description = "收件人手机")
    private String receiverMobile;

    @Schema(description = "售后状态", example = "1")
    private Integer refundStatus;

    @Schema(description = "退款金额，单位：分", example = "13273")
    private Integer refundPrice;

    @Schema(description = "使用的积分")
    private Integer usePoint;

    @Schema(description = "积分抵扣的金额", example = "32711")
    private Integer pointPrice;

    @Schema(description = "赠送的积分")
    private Integer givePoint;

    @Schema(description = "退还的使用的积分")
    private Integer refundPoint;

    @Schema(description = "VIP 减免金额，单位：分", example = "15682")
    private Integer vipPrice;

    @Schema(description = "是否虚拟订单")
    private Boolean virtual;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}