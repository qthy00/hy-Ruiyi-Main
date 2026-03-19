package cn.iocoder.yudao.module.tools.dal.dataobject.decrypt;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * zip压缩包 - md5记录 DO
 *
 * @author Lilia
 */
@TableName("cms_tools_zip_md5_info")
@KeySequence("cms_tools_zip_md5_info_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolsZipDecryptDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 已确认正确的密码ID，关联到密码表的id字段
     */
    private Long confirmedPasswordId;
    /**
     * 压缩包的MD5值（32位字符串），唯一标识一个压缩包
     */
    private String md5Hash;
    /**
     * 该MD5对应的密码总数，避免频繁count查询
     */
    private Integer totalPasswords;

    /**
     * 有效密码数, 有效率≥60% 的密码数量
     */
    private Integer validCount;


}
