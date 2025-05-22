package cn.iocoder.yudao.module.system.dal.dataobject.riskEvent;

import cn.iocoder.yudao.module.system.enums.riskEvent.UserRiskTypeEnum;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户风险行为 DO
 *
 * @author Lilia
 */
@TableName(value = "system_user_risk_event", autoResultMap = true)
@KeySequence("system_user_risk_event_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRiskEventDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 所属用户ID
     */
    private Long userId;
    /**
     * 用户类型
     */
    private Integer userType;
    /**
     * 风险行为类型
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private UserRiskTypeEnum riskType;
    /**
     * 详细描述
     */
    private String description;
    /**
     * 风险等级
     */
    private Integer riskLevel;
    /**
     * 来源 IP地址
     */
    private String ip;
    /**
     * UA字符串
     */
    private String userAgent;

}