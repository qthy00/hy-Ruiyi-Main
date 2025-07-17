package cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 售后订单新增/修改 Request VO")
@Data
public class SwapAfterSaleSaveReqVO {

    @Schema(description = "售后编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "8683")
    private Long id;

    @Schema(description = "售后单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "售后单号不能为空")
    private String no;

    @Schema(description = "售后类型", example = "2")
    private Integer type;

    @Schema(description = "售后状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "售后状态不能为空")
    private Integer status;

    @Schema(description = "售后方式", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "售后方式不能为空")
    private Integer way;

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "17229")
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    @Schema(description = "申请原因", requiredMode = Schema.RequiredMode.REQUIRED, example = "不喜欢")
    @NotEmpty(message = "申请原因不能为空")
    private String applyReason;

    @Schema(description = "补充描述", example = "随便")
    private String applyDescription;

    @Schema(description = "补充凭证图片")
    private String applyPicUrls;

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "12002")
    @NotNull(message = "订单编号不能为空")
    private Long orderId;

    @Schema(description = "订单流水号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "订单流水号不能为空")
    private String orderNo;

    @Schema(description = "订单项编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "30036")
    @NotNull(message = "订单项编号不能为空")
    private Long orderItemId;

    @Schema(description = "商品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23853")
    @NotNull(message = "商品编号不能为空")
    private Long itemId;

    @Schema(description = "商品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "商品名称不能为空")
    private String itemName;

    @Schema(description = "审批时间")
    private LocalDateTime auditTime;

    @Schema(description = "审批人", example = "2575")
    private Long auditUserId;

    @Schema(description = "审批备注", example = "不喜欢")
    private String auditReason;

    @Schema(description = "退款金额，单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "22264")
    @NotNull(message = "退款金额，单位：分不能为空")
    private Integer refundPrice;

    @Schema(description = "支付退款编号", example = "14317")
    private Long payRefundId;

    @Schema(description = "退款时间")
    private LocalDateTime refundTime;

}