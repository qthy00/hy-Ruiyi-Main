package cn.iocoder.yudao.module.member.dal.dataobject.tool;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * zip压缩包 - 标记记录 DO
 *
 * @author Lilia
 */
@TableName("member_tool_zip_mark")
@KeySequence("member_tool_zip_mark_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberToolZipMarkDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 密码ID
     */
    private Long passwordId;
    /**
     * 标记用户ID
     */
    private Long markUserId;
    /**
     * 标记类型（是否有效，0-无效，1-有效）
     */
    private Boolean type;
    /**
     * 标记理由
     */
    private String reason;
    /**
     * 是否修改过（0-否，1-是）
     */
    private Boolean modified;


}