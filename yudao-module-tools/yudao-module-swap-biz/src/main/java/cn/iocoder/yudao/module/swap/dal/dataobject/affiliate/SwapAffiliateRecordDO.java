package cn.iocoder.yudao.module.swap.dal.dataobject.affiliate;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 佣金记录 DO
 *
 * @author Lilia
 */
@TableName("swap_affiliate_record")
@KeySequence("swap_affiliate_record_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwapAffiliateRecordDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Integer id;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 业务编号
     */
    private String bizId;
    /**
     * 业务类型：1-订单，2-提现
     */
    private Integer bizType;
    /**
     * 标题
     */
    private String title;
    /**
     * 金额
     */
    private Integer price;
    /**
     * 当前总佣金
     */
    private Integer totalPrice;
    /**
     * 说明
     */
    private String description;
    /**
     * 状态：0-待结算，1-已结算，2-已取消
     */
    private Integer status;
    /**
     * 冻结时间（天）
     */
    private Integer frozenDays;
    /**
     * 解冻时间
     */
    private LocalDateTime unfreezeTime;
    /**
     * 来源用户等级
     */
    private Integer sourceUserLevel;
    /**
     * 来源用户编号
     */
    private Long sourceUserId;
    /**
     * 站点ID
     */
    private Long siteId;

}