package cn.iocoder.yudao.module.cms.dal.dataobject.config;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 组合数据 DO
 *
 * @author Lilia
 */
@TableName("cms_settings_group")
@KeySequence("cms_settings_group_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSettingsGroupDO extends BaseDO {

    /**
     * 组合数据ID
     */
    @TableId
    private Long id;
    /**
     * 分类id
     */
    private Long cateId;
    /**
     * 所属站点id
     */
    private Long siteId;
    /**
     * 数据组名称
     */
    private String name;
    /**
     * 数据提示
     */
    private String info;
    /**
     * 数据字段
     */
    private String configName;
    /**
     * 数据组字段以及类型（json数据）
     */
    private String fields;

}