package cn.iocoder.yudao.module.activation.dal.dataobject.code;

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
 * 激活码批次 DO
 *
 * @author Lilia
 */
@TableName(value = "activation_code_batch", autoResultMap = true)
@KeySequence("activation_code_batch_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivationCodeBatchDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Long id;
    /**
     * 关联工具ID
     */
    private Long ruleId;
    /**
     * 关联数据ID
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> dataIds;

    /**
     * 用途标识，例如 tool、vip、coupon
     */
    private String purpose;
    /**
     * 批次名称
     */
    private String name;
    /**
     * 批次描述
     */
    private String description;
    /**
     * 生成的激活码数量
     */
    private Integer quantity;
    /**
     * 已生成数量
     */
    private Integer generatedQuantity;
    /**
     * 已销售数量
     */
    private Integer soldQuantity;
    /**
     * 已激活数量
     */
    private Integer activatedQuantity;
    /**
     * 单个激活码价格
     */
    private Integer price;
    /**
     * 激活码有效期结束时间
     */
    private LocalDateTime validTo;
    /**
     * 激活码有效期起始时间
     */
    private LocalDateTime validFrom;
    /**
     * 状态：1=启用，0=禁用
     */
    private Integer status;


}
