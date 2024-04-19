package cn.iocoder.yudao.module.cms.dal.dataobject.config;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 数据表管理 DO
 *
 * @author Lilia
 */
@TableName("cms_settings_dbtable")
@KeySequence("cms_settings_dbtable_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsDataTableDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 模型id
     */
    private Long modId;
    /**
     * 归属网站id
     */
    private Long siteId;
    /**
     * 数据表名
     */
    private String tableName;
    /**
     * 数据表标识
     */
    private String name;
    /**
     * 是否为默认表
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Boolean isDefault;
    /**
     * 描述
     */
    private String description;

}