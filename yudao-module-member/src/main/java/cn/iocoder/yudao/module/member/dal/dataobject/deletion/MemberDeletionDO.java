package cn.iocoder.yudao.module.member.dal.dataobject.deletion;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 会员注销日志 DO
 *
 * @author Lilia
 */
@TableName("member_deletion_logs")
@KeySequence("member_deletion_logs_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDeletionDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private String userId;
    /**
     * 注销时间
     */
    private LocalDateTime deletedAt;
    /**
     * 注销原因
     */
    private Integer reason;
    /**
     * 补充说明
     */
    private String remark;
    /**
     * IP
     */
    private String ip;

}