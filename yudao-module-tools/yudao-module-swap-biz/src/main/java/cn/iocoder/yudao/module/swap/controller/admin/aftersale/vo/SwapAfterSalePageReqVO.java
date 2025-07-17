package cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 售后订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SwapAfterSalePageReqVO extends PageParam {

    @Schema(description = "售后单号")
    private String no;

    @Schema(description = "售后类型", example = "2")
    private Integer type;

    @Schema(description = "售后状态", example = "2")
    private Integer status;

    @Schema(description = "售后方式")
    private Integer way;

    @Schema(description = "用户编号", example = "17229")
    private Long userId;

    @Schema(description = "申请原因", example = "不喜欢")
    private String applyReason;

    @Schema(description = "补充描述", example = "随便")
    private String applyDescription;

    @Schema(description = "补充凭证图片")
    private String applyPicUrls;

    @Schema(description = "订单编号", example = "12002")
    private Long orderId;

    @Schema(description = "订单流水号")
    private String orderNo;

    @Schema(description = "订单项编号", example = "30036")
    private Long orderItemId;

    @Schema(description = "商品编号", example = "23853")
    private Long itemId;

    @Schema(description = "商品名称", example = "芋艿")
    private String itemName;

    @Schema(description = "审批时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] auditTime;

    @Schema(description = "审批人", example = "2575")
    private Long auditUserId;

    @Schema(description = "审批备注", example = "不喜欢")
    private String auditReason;

    @Schema(description = "退款金额，单位：分", example = "22264")
    private Integer refundPrice;

    @Schema(description = "支付退款编号", example = "14317")
    private Long payRefundId;

    @Schema(description = "退款时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] refundTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}