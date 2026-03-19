package cn.iocoder.yudao.module.swap.dal.dataobject.affiliate;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 分销用户 DO
 *
 * @author Lilia
 */
@TableName("swap_affiliate_user")
@KeySequence("swap_affiliate_user_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwapAffiliateUserDO extends BaseDO {

    /**
     * 用户编号
     * 对应 MemberUserDO 的 id 字段
     */
    @TableId
    private Long id;
    /**
     * 推广员编号
     */
    private Long bindUserId;
    /**
     * 推广员绑定时间
     */
    private LocalDateTime bindUserTime;
    /**
     * 是否成为推广员
     */
    private Boolean brokerageEnabled;
    /**
     * 成为分销员时间
     */
    private LocalDateTime brokerageTime;
    /**
     * 可用佣金
     */
    private Integer brokeragePrice;
    /**
     * 冻结佣金
     */
    private Integer frozenPrice;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 站点ID
     */
    private Long itemId;


}