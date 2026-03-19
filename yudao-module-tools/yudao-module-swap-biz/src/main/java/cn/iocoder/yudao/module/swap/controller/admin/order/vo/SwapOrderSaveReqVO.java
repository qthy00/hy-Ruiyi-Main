package cn.iocoder.yudao.module.swap.controller.admin.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - Swap交易订单新增/修改 Request VO")
@Data
public class SwapOrderSaveReqVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "21233")
    private Long id;

    @Schema(description = "订单流水号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "订单流水号不能为空")
    private String no;

    @Schema(description = "订单类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "订单类型不能为空")
    private Integer type;

    @Schema(description = "订单来源终端", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "订单来源终端不能为空")
    private Integer terminal;

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13636")
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    @Schema(description = "用户 IP", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "用户 IP不能为空")
    private String userIp;

    @Schema(description = "用户备注", example = "你说的对")
    private String userRemark;

    @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "订单状态不能为空")
    private Integer status;

    @Schema(description = "取消类型", example = "2")
    private Integer cancelType;

    @Schema(description = "商家备注", example = "你猜")
    private String remark;

    @Schema(description = "支付订单编号", example = "10517")
    private Long payOrderId;

    @Schema(description = "是否已支付：[0:未支付 1:已经支付过]", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "是否已支付：[0:未支付 1:已经支付过]不能为空")
    private Boolean payStatus;

    @Schema(description = "订单支付时间")
    private LocalDateTime payTime;

    @Schema(description = "支付成功的支付渠道")
    private String payChannelCode;

    @Schema(description = "订单完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "订单取消时间")
    private LocalDateTime cancelTime;

    @Schema(description = "商品原价（总），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "1006")
    @NotNull(message = "商品原价（总），单位：分不能为空")
    private Integer totalPrice;

    @Schema(description = "订单优惠（总），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "32604")
    @NotNull(message = "订单优惠（总），单位：分不能为空")
    private Integer discountPrice;

    @Schema(description = "订单调价（总），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "9451")
    @NotNull(message = "订单调价（总），单位：分不能为空")
    private Integer adjustPrice;

    @Schema(description = "应付金额（总），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "32166")
    @NotNull(message = "应付金额（总），单位：分不能为空")
    private Integer payPrice;

    @Schema(description = "发货时间")
    private LocalDateTime deliveryTime;

    @Schema(description = "收件人手机", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "收件人手机不能为空")
    private String receiverMobile;

    @Schema(description = "售后状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "售后状态不能为空")
    private Integer refundStatus;

    @Schema(description = "退款金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "13273")
    @NotNull(message = "退款金额，单位：分不能为空")
    private Integer refundPrice;

    @Schema(description = "使用的积分", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "使用的积分不能为空")
    private Integer usePoint;

    @Schema(description = "积分抵扣的金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "32711")
    @NotNull(message = "积分抵扣的金额不能为空")
    private Integer pointPrice;

    @Schema(description = "赠送的积分", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "赠送的积分不能为空")
    private Integer givePoint;

    @Schema(description = "退还的使用的积分", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "退还的使用的积分不能为空")
    private Integer refundPoint;

    @Schema(description = "VIP 减免金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "15682")
    @NotNull(message = "VIP 减免金额，单位：分不能为空")
    private Integer vipPrice;

    @Schema(description = "是否虚拟订单", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否虚拟订单不能为空")
    private Boolean virtual;

}