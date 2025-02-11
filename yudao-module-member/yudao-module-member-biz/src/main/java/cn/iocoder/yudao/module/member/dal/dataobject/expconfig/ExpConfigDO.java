package cn.iocoder.yudao.module.member.dal.dataobject.expconfig;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 指定行为，获取奖励配置表 DO
 *
 * @author 叶福东
 */
@TableName("member_exp_config")
@KeySequence("member_exp_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpConfigDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Long id;
    /**
     * 操作项唯一标识
     *
     * 枚举 {@link TODO member_action 对应的类}
     */
    private String opType;
    /**
     * 等级类型
     */
    private String levelType;
    /**
     * 经验值
     */
    private Integer exp;
    /**
     * 每日经验值生效次数上限
     */
    private Integer dayLimit;
    /**
     * 总经验值生效次数上限
     */
    private Integer totalLimit;
    /**
     * 备忘
     */
    private String text;
    /**
     * 状态
     */
    private Boolean status;
    /**
     * 删除时间
     */
    private LocalDateTime deletedTime;

}