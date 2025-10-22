package cn.iocoder.yudao.module.activation.dal.dataobject.rule;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.mybatis.core.type.LongListTypeHandler;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 激活码规则配置 DO
 *
 * @author Lilia
 */
@TableName(value = "activation_rule", autoResultMap = true)
@KeySequence("activation_rule_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivationRuleDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 规则名称，例如：工具A激活码规则
     */
    private String name;
    /**
     * 对应工具ID，可为空，表示通用
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> dataIds;

    /**
     * 归属部门ID
     */
    private Long deptId;
    /**
     * 用途标识，例如 tool、vip、coupon
     */
    private String purpose;
    /**
     * 规则描述/备注
     */
    private String description;
    /**
     * 激活码单价(单位分)
     */
    private Integer price;
    /**
     * 领取支付押金比例(%)，0-100
     */
    private Integer depositRatio;
    /**
     * 单次生成的最大数量
     */
    private Integer generateCount;
    /**
     * 有效天数（相对有效期），为空表示使用 绝对有效期
     */
    private Integer validDays;
    /**
     * 有效期开始时间（绝对有效期，可选）
     */
    private LocalDateTime validFrom;
    /**
     * 有效期结束时间（绝对有效期，可选）
     */
    private LocalDateTime validTo;
    /**
     * 状态：0=启用，1=关闭
     */
    private Integer status;


}
