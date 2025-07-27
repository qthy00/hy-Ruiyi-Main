package cn.iocoder.yudao.module.swap.controller.admin.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - Swap交易订单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SwapOrderRespVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "21233")
    @ExcelProperty("订单编号")
    private Long id;

    @Schema(description = "订单流水号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("订单流水号")
    private String no;


    @Schema(description = "用户昵称", example = "你说的对")
    @ExcelProperty("用户昵称")
    private String userNickname;

    @Schema(description = "商品名", example = "你说的对")
    @ExcelProperty("商品名")
    private String itemName;

    @Schema(description = "商品LOGO", example = "你说的对")
    @ExcelProperty("商品LOGO")
    private String itemLogo;

    @Schema(description = "商品原价", example = "你说的对")
    @ExcelProperty("商品原价")
    private Integer totalPrice;

    @Schema(description = "商品数量", example = "你说的对")
    @ExcelProperty("商品数量")
    private Integer quantity;

    @Schema(description = "应付金额（总），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "32166")
    @ExcelProperty("应付金额（总），单位：分")
    private Integer payPrice;

    @Schema(description = "售后状态", example = "你说的对")
    @ExcelProperty("售后状态")
    private Integer afterSaleStatus;

    @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("订单状态")
    private Integer status;

    @Schema(description = "订单支付时间")
    @ExcelProperty("订单支付时间")
    private LocalDateTime payTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;


    @Schema(description = "支付成功的支付渠道", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("支付成功的支付渠道")
    private String payChannelCode;





    @Schema(description = "订单类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("订单类型")
    private Integer type;

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13636")
    @ExcelProperty("用户编号")
    private Long userId;









    @Schema(description = "是否已支付：[0:未支付 1:已经支付过]", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("是否已支付：[0:未支付 1:已经支付过]")
    private Boolean payStatus;



    @Schema(description = "订单完成时间")
    @ExcelProperty("订单完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "订单取消时间")
    @ExcelProperty("订单取消时间")
    private LocalDateTime cancelTime;

    @Schema(description = "订单优惠（总），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "32604")
    @ExcelProperty("订单优惠（总），单位：分")
    private Integer discountPrice;




    @Schema(description = "售后状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("售后状态")
    private Integer refundStatus;

    @Schema(description = "退款金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "13273")
    @ExcelProperty("退款金额，单位：分")
    private Integer refundPrice;

    @Schema(description = "积分抵扣的金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "32711")
    @ExcelProperty("积分抵扣的金额")
    private Integer pointPrice;

    @Schema(description = "退还的使用的积分", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("退还的使用的积分")
    private Integer refundPoint;

    @Schema(description = "VIP 减免金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "15682")
    @ExcelProperty("VIP 减免金额，单位：分")
    private Integer vipPrice;


}