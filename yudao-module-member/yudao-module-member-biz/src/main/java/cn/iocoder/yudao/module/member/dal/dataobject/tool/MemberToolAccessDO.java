package cn.iocoder.yudao.module.member.dal.dataobject.tool;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户工具访问记录 DO
 *
 * @author Lilia
 */
@TableName("member_tool_access")
@KeySequence("member_tool_access_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberToolAccessDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 工具ID
     */
    private Long toolId;
    /**
     * 权限类型：lifetime, subscription, count, trial
     */
    private String accessType;
    /**
     * 剩余次数
     */
    private Integer remainingUses;
    /**
     * 到期时间
     */
    private LocalDateTime expiredAt;



}