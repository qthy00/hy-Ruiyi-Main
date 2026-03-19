package cn.iocoder.yudao.module.swap.dal.dataobject.aftersalelog;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * Swap售后订单日志 DO
 *
 * @author Lilia
 */
@TableName("swap_after_sale_log")
@KeySequence("swap_after_sale_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwapAfterSaleLogDO extends BaseDO {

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
     * 用户类型
     */
    private Integer userType;
    /**
     * 售后编号
     */
    private Long afterSaleId;
    /**
     * 售后状态（之前）
     */
    private Integer beforeStatus;
    /**
     * 售后状态（之后）
     */
    private Integer afterStatus;
    /**
     * 操作类型
     */
    private Integer operateType;
    /**
     * 操作明细
     */
    private String content;

}