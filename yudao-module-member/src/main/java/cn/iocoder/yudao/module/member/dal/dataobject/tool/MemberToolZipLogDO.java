package cn.iocoder.yudao.module.member.dal.dataobject.tool;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * zip压缩包 - 行为日志 DO
 *
 * @author Lilia
 */
@TableName("member_tool_zip_log")
@KeySequence("member_tool_zip_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberToolZipLogDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 操作类型（是否有效，0-新增，1-标记）
     */
    private Integer type;
    /**
     * IP地址
     */
    private String ip;
    /**
     * 关联ID
     */
    private Long dataId;


}
