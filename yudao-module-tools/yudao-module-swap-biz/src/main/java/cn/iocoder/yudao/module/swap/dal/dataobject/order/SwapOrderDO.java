package cn.iocoder.yudao.module.swap.dal.dataobject.order;

import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderAfterSaleStatusEnum;
import lombok.*;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * Swap交易订单 DO
 *
 * @author Lilia
 */
@TableName("swap_order")
@KeySequence("swap_order_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwapOrderDO extends BaseDO {

    /**
     * 订单编号
     */
    @TableId
    private Long id;
    /**
     * 订单流水号
     */
    private String no;
    /**
     * 订单类型
     */
    private Integer type;
    /**
     * 订单来源终端
     */
    private Integer terminal;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 用户 IP
     */
    private String userIp;
    /**
     * 用户备注
     */
    private String userRemark;
    /**
     * 订单状态
     */
    private Integer status;
    /**
     * 取消类型
     */
    private Integer cancelType;
    /**
     * 商家备注
     */
    private String remark;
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
    /**
     * 支付成功的支付渠道
     */
    private String payChannelCode;
    /**
     * 订单完成时间
     */
    private LocalDateTime finishTime;
    /**
     * 订单取消时间
     */
    private LocalDateTime cancelTime;
    /**
     * 商品原价（总），单位：分
     */
    private Integer totalPrice;
    /**
     * 订单优惠（总），单位：分
     */
    private Integer discountPrice;
    /**
     * 订单调价（总），单位：分
     */
    private Integer adjustPrice;
    /**
     * 应付金额（总），单位：分
     */
    private Integer payPrice;
    /**
     * 发货时间
     */
    private LocalDateTime deliveryTime;
    /**
     * 收件人手机
     */
    private String receiverMobile;
    /**
     * 售后状态
     */
    private Integer refundStatus;
    /**
     * 退款金额，单位：分
     */
    private Integer refundPrice;
    /**
     * 使用的积分
     */
    private Integer usePoint;
    /**
     * 积分抵扣的金额
     */
    private Integer pointPrice;
    /**
     * 赠送的积分
     */
    private Integer givePoint;
    /**
     * 退还的使用的积分
     */
    private Integer refundPoint;
    /**
     * VIP 减免金额，单位：分
     */
    private Integer vipPrice;
    /**
     * 是否虚拟订单
     */
    private Boolean isVirtual;

    /**
     * 商品编号
     */
    private Long itemId;
    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 售后单编号
     *
     * 关联 {@link SwapAfterSaleDO#getId()} 字段
     */
    private Long afterSaleId;

    /**
     * 售后状态
     *
     * 枚举 {@link SwapOrderAfterSaleStatusEnum}
     */
    private Integer afterSaleStatus;

    /**
     * 商品名
     */
    @TableField(exist = false)
    private String subject;
    /**
     * 商品描述
     */
    @TableField(exist = false)
    private String description;


    @TableField(exist = false)
    private String subjectLogo;



}