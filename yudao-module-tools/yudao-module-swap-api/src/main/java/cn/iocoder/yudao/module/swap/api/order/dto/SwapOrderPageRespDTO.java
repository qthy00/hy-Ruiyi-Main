package cn.iocoder.yudao.module.swap.api.order.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 16:51
 **/

@Data
public class SwapOrderPageRespDTO {

    private Long id;

    /**
     * 商品名
     */
    private String itemName;

    private Integer payPrice;

    /**
     * 售后状态
     */
    private Integer refundStatus;
    /**
     * 退款金额，单位：分
     */
    private Integer refundPrice;

    private Integer status;

    private LocalDateTime[] createTime;

    /**
     * 支付订单编号
     */
    private Long payOrderId;

    /**
     * 是否已支付：[0:未支付 1:已经支付过]
     */
    private Boolean payStatus;

    /**
     * 订单支付时间
     */
    private LocalDateTime payTime;
}
