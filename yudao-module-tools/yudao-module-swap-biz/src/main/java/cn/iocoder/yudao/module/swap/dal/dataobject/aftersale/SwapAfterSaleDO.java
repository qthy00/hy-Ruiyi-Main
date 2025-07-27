package cn.iocoder.yudao.module.swap.dal.dataobject.aftersale;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 售后订单 DO
 *
 * @author Lilia
 */
@TableName(value = "swap_after_sale", autoResultMap = true)
@KeySequence("swap_after_sale_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwapAfterSaleDO extends BaseDO {

    /**
     * 售后编号
     */
    @TableId
    private Long id;
    /**
     * 售后单号
     */
    private String no;
    /**
     * 售后类型
     */
    private Integer type;
    /**
     * 售后状态
     */
    private Integer status;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 申请原因
     */
    private String applyReason;
    /**
     * 补充描述
     */
    private String applyDescription;
    /**
     * 补充凭证图片
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> applyPicUrls;
    /**
     * 订单编号
     */
    private Long orderId;
    /**
     * 订单流水号
     */
    private String orderNo;

    /**
     * 商品编号
     */
    private Long itemId;
    /**
     * 商品名称
     */
    private String itemName;
    /**
     * 商品描述
     */
    private String itemDescription;
    /**
     * 商品LOGO
     */
    private String itemLogo;
    /**
     * 审批时间
     */
    private LocalDateTime auditTime;
    /**
     * 审批人
     */
    private Long auditUserId;
    /**
     * 审批备注
     */
    private String auditReason;
    /**
     * 退款金额，单位：分
     */
    private Integer refundPrice;
    /**
     * 支付退款编号
     */
    private Long payRefundId;
    /**
     * 退款时间
     */
    private LocalDateTime refundTime;

}