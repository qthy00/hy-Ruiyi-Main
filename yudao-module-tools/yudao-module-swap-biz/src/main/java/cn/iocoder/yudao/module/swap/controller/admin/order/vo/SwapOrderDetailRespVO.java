package cn.iocoder.yudao.module.swap.controller.admin.order.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/28 00:19
 **/
@Schema(description = "管理后台 - 交易订单的详情 Response VO")
@Data
public class SwapOrderDetailRespVO {


    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "21233")
    private Long id;

    @Schema(description = "订单流水号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String no;

    @Schema(description = "用户昵称", example = "你说的对")
    private String userNickname;

    @Schema(description = "商品名", example = "你说的对")
    private String itemName;

    @Schema(description = "商品LOGO", example = "你说的对")
    private String itemLogo;

    @Schema(description = "用户备注", example = "你说的对")
    private String userRemark;

    @Schema(description = "商家备注", example = "你说的对")
    private String remark;

    @Schema(description = "支付订单编号", example = "10517")
    private Long payOrderId;

    @Schema(description = "支付成功的支付渠道", requiredMode = Schema.RequiredMode.REQUIRED)
    private String payChannelCode;

    @Schema(description = "应付金额（总），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "32166")
    private Integer payPrice;


    @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status;

    @Schema(description = "商品原价", example = "你说的对")
    private Integer totalPrice;

    @Schema(description = "商品数量", example = "你说的对")
    private Integer quantity;

    @Schema(description = "订单调价（总），单位：分", requiredMode = Schema.RequiredMode.REQUIRED, example = "9451")
    private Integer adjustPrice;


    /**
     * 操作日志列表
     */
    private List<OrderLog> logs;

    @Schema(description = "管理后台 - 交易订单的操作日志")
    @Data
    public static class OrderLog {

        @Schema(description = "操作详情", requiredMode = Schema.RequiredMode.REQUIRED, example = "订单发货")
        private String content;

        @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2023-06-01 10:50:20")
        private LocalDateTime createTime;

        @Schema(description = "用户类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer userType;

    }
}
