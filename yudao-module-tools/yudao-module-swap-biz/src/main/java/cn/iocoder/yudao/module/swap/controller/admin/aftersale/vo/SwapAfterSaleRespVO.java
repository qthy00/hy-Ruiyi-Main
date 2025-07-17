package cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 售后订单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SwapAfterSaleRespVO {

    @Schema(description = "售后编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "8683")
    @ExcelProperty("售后编号")
    private Long id;

    @Schema(description = "售后单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("售后单号")
    private String no;

    @Schema(description = "售后类型", example = "2")
    @ExcelProperty("售后类型")
    private Integer type;

    @Schema(description = "售后状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("售后状态")
    private Integer status;

    @Schema(description = "售后方式", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("售后方式")
    private Integer way;

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "17229")
    @ExcelProperty("用户编号")
    private Long userId;

    @Schema(description = "申请原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "不喜欢")
    @ExcelProperty("申请原因")
    private String applyReason;

    @Schema(description = "补充描述", example = "随便")
    @ExcelProperty("补充描述")
    private String applyDescription;

    @Schema(description = "补充凭证图片")
    @ExcelProperty("补充凭证图片")
    private String applyPicUrls;

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "12002")
    @ExcelProperty("订单编号")
    private Long orderId;

    @Schema(description = "订单流水号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("订单流水号")
    private String orderNo;

    @Schema(description = "订单项编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "30036")
    @ExcelProperty("订单项编号")
    private Long orderItemId;

    @Schema(description = "商品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23853")
    @ExcelProperty("商品编号")
    private Long itemId;

    @Schema(description = "商品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("商品名称")
    private String itemName;

    @Schema(description = "审批时间")
    @ExcelProperty("审批时间")
    private LocalDateTime auditTime;

    @Schema(description = "审批人", example = "2575")
    @ExcelProperty("审批人")
    private Long auditUserId;

    @Schema(description = "审批备注", example = "不喜欢")
    @ExcelProperty("审批备注")
    private String auditReason;

    @Schema(description = "退款金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "22264")
    @ExcelProperty("退款金额，单位：分")
    private Integer refundPrice;

    @Schema(description = "支付退款编号", example = "14317")
    @ExcelProperty("支付退款编号")
    private Long payRefundId;

    @Schema(description = "退款时间")
    @ExcelProperty("退款时间")
    private LocalDateTime refundTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}