package cn.iocoder.yudao.module.cms.dal.dataobject.model;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 内容模型 DO
 *
 * @author Lilia
 */
@TableName(CmsModelDO.TABLE_NAME)
@KeySequence("cms_model_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsModelDO extends BaseDO {

    public static final String TABLE_NAME = "cms_model";

    /**
     * 模型ID
     */
    @TableId
    private Long id;
    /**
     * 模型分类
     */
    private String ownerType;
    /**
     * 模型分类关联ID
     */
    private String ownerId;
    /**
     * 模型名称
     */
    private String name;
    /**
     * 唯一标识编码
     */
    private String code;
    /**
     * 模型数据保存表名
     */
    private String tableName;
    /**
     * 内容类型
     */
    private String contentType;

    /**
     * 备注
     */
    private String remark;

    @TableField(exist = false)
    private Boolean isDefaultTable;
}