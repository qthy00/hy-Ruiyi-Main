package cn.iocoder.yudao.module.swap.dal.dataobject.affiliate;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 佣金提现 DO
 *
 * @author Lilia
 */
@TableName("swap_affiliate_withdraw")
@KeySequence("swap_affiliate_withdraw_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwapAffiliateWithdrawDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 提现金额
     */
    private Integer price;
    /**
     * 提现手续费
     */
    private Integer feePrice;
    /**
     * 当前总佣金
     */
    private Integer totalPrice;
    /**
     * 提现类型：1-钱包；2-银行卡；3-微信；4-支付宝
     */
    private Integer type;
    /**
     * 真实姓名
     */
    private String name;
    /**
     * 账号
     */
    private String accountNo;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 开户地址
     */
    private String bankAddress;
    /**
     * 收款码
     */
    private String accountQrCodeUrl;
    /**
     * 状态：0-审核中，10-审核通过 20-审核不通过；预留：11 - 提现成功；21-提现失败
     */
    private Integer status;
    /**
     * 审核驳回原因
     */
    private String auditReason;
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    /**
     * 备注
     */
    private String remark;

}