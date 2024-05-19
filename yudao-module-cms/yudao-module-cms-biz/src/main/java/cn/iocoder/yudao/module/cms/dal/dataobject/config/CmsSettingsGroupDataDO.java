package cn.iocoder.yudao.module.cms.dal.dataobject.config;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 组合数据详情 DO
 *
 * @author Lilia
 */
@TableName("cms_settings_group_data")
@KeySequence("cms_settings_group_data_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSettingsGroupDataDO extends BaseDO {

    /**
     * 组合数据详情ID
     */
    @TableId
    private Long id;
    /**
     * 对应的数据组id
     */
    private Long gid;
    /**
     * 数据组对应的数据值（json数据）
     */
    private String value;
    /**
     * 添加数据时间
     */
    private Integer addTime;
    /**
     * 数据排序
     */
    private Integer sort;
    /**
     * 状态（1：开启；2：关闭；）
     */
    private Boolean status;

}