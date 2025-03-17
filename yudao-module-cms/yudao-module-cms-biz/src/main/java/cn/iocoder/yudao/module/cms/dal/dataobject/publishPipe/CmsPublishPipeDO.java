package cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 发布通道 DO
 *
 * @author Lilia
 */
@TableName(CmsPublishPipeDO.TABLE_NAME)
@KeySequence("cms_publishpipe_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsPublishPipeDO extends BaseDO {

    public static final String TABLE_NAME = "cms_publishpipe";

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 发布点名称
     */
    private String name;
    /**
     * 发布点编码（同站点唯一标识）
     */
    private String code;
    /**
     * 状态 0 启用 1 关闭 
     */
    private Integer status;
    /**
     * 排序
     */
    private Long sort;
    /**
     * 备注
     */
    private String remark;

}