package cn.iocoder.yudao.module.cms.dal.dataobject.link;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 友链分组 DO
 *
 * @author Lilia
 */
@TableName("cms_link_group")
@KeySequence("cms_link_group_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsLinkGroupDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 分组名称
     */
    private String name;
    /**
     * 分组编码
     */
    private String code;
    /**
     * 排序标识
     */
    private Long sortFlag;
    /**
     * 备注
     */
    private String remark;

}