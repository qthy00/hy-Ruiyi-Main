package cn.iocoder.yudao.module.swap.dal.dataobject.affiliate;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.pay.enums.PayChannelEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawStatusEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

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
     * 关联 MemberUserDO 的 id 字段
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
     * 枚举 {@link AffiliateWithdrawTypeEnum}
     */
    private Integer type;
    /**
     * 提现姓名
     * 1. {@link AffiliateWithdrawTypeEnum#BANK}：银行开户人
     * 2. {@link AffiliateWithdrawTypeEnum#WECHAT_API}：微信真名
     * 3. {@link AffiliateWithdrawTypeEnum#ALIPAY_API}：支付宝真名
     */
    private String userName;
    /**
     * 提现账号
     * 1. {@link AffiliateWithdrawTypeEnum#BANK}：银行账号
     * 2. {@link AffiliateWithdrawTypeEnum#WECHAT_API}：微信 openid
     * 3. {@link AffiliateWithdrawTypeEnum#ALIPAY_API}：支付宝账号
     */
    private String userAccount;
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
    private String qrCodeUrl;
    /**
     * 状态：0-审核中，10-审核通过 20-审核不通过；预留：11 - 提现成功；21-提现失败
     *      * 枚举 {@link AffiliateWithdrawStatusEnum}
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

    // ========== 转账相关字段 ==========

    /**
     * 转账单编号
     *
     * 关联 {@link cn.iocoder.yudao.module.pay.api.transfer.dto.PayTransferRespDTO#getId()}
     */
    private Long payTransferId;
    /**
     * 转账渠道
     *
     * 枚举 {@link PayChannelEnum}
     */
    private String transferChannelCode;
    /**
     * 转账成功时间
     */
    private LocalDateTime transferTime;
    /**
     * 转账错误提示
     */
    private String transferErrorMsg;

}