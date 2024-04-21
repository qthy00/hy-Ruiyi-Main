package cn.iocoder.yudao.module.cms.dal.dataobject.config;

import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenTableDO;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 数据表字段定义 DO
 *
 * @author Lilia
 */
@TableName("cms_settings_dbcolumn")
@KeySequence("cms_settings_dbcolumn_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsDataColumnDO extends BaseDO {

    /**
     * 编号
     *
     */
    @TableId
    private Long id;
    /**
     * 表编号
     * 关联 {@link CmsDataTableDO#getId()}
     */
    private Long tableId;
    /**
     * 字段名
     * 关联 {@link TableField#getName()}
     */
    private String columnName;
    /**
     * 字段类型
     * 关联 {@link TableField.MetaInfo#getJdbcType()}
     */
    private String dataType;
    /**
     * 字段描述
     * 关联 {@link TableField#getComment()}
     */
    private String columnComment;
    /**
     * 是否允许为空
     * 关联 {@link TableField.MetaInfo#isNullable()}
     */
    private Boolean nullable;
    /**
     * 是否主键
     * 关联 {@link TableField#isKeyFlag()}
     */
    private Boolean primaryKey;
    /**
     * 是否自增
     * 关联 {@link TableField#isKeyIdentityFlag()}
     */
    private Boolean autoIncrement;
    /**
     * 长度
     * {@link TableField.MetaInfo#getLength()}
     */
    private Integer length;
    /**
     * 精度
     * {@link TableField.MetaInfo#getScale()}
     */
    private Integer scale;
    /**
     * 默认值
     * {@link TableField.MetaInfo#getDefaultValue()}
     */
    private String defaultValue;

}