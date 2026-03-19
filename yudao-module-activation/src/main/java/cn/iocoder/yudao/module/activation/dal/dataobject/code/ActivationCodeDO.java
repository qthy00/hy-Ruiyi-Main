package cn.iocoder.yudao.module.activation.dal.dataobject.code;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.mybatis.core.type.LongListTypeHandler;
import cn.iocoder.yudao.module.activation.enums.ActivationCodeStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 激活码主 DO
 *
 * @author Lilia
 */
@TableName(value = "activation_code", autoResultMap = true)
@KeySequence("activation_code_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivationCodeDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 所属批次ID
     */
    private Long batchId;
    /**
     * 激活码
     */
    private String code;
    /**
     * 关联工具ID
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> dataIds;
    /**
     * 状态
     */
    private ActivationCodeStatusEnum status;
    /**
     * 激活时间
     */
    private LocalDateTime activatedTime;
    /**
     * 商户ID
     */
    private Long merchantId;
    /**
     * 使用人user_id
     */
    private Long activatedBy;
    /**
     * 销售渠道：1=官网，2=第三方平台A，3=第三方平台B，4=其他
     */
    private Integer salesChannel;
    /**
     * 销售价格
     */
    private Integer price;
    /**
     * 销售时间
     */
    private LocalDateTime soldTime;
    /**
     * 激活码失效时间
     */
    private LocalDateTime expireTime;

    /**
     * 用途标识，例如 tool、vip、coupon
     */
    private String purpose;

    /**
     * 所激活的数据ID
     */
    private Long activatedDataId;
}
