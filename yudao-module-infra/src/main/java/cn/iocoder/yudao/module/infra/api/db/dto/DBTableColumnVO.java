package cn.iocoder.yudao.module.infra.api.db.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/23 14:09
 **/
@Data
@NoArgsConstructor
public class DBTableColumnVO {

    /**
     * 字段名称（COLUMN_NAME）
     */
    private String columnName;

    /**
     * 字段类型（DATA_TYPE）
     * 来自 java.sql.Types 的 SQL 类型
     */
    private String dataType;

    /**
     * 是否主键
     */
    private Boolean primaryKey;

    /**
     * 是否可为空
     */
    private Boolean nullable;

    /**
     * 字段注释
     */
    private String columnComment;

    /**
     * 默认值
     */
    private String defaultValue;

    /**
     * 是否自增
     */
    private boolean autoIncrement;

    /**
     * Java 属性类型
     *
     * 例如说 String、Boolean 等等
     *
     * 关联 {@link TableField#getColumnType()}
     */
    private String javaType;
    /**
     * Java 属性名
     *
     * 关联 {@link TableField#getPropertyName()}
     */
    private String javaField;


    public DBTableColumnVO(String name,String dataType, String defaultValue,  Boolean nullable, Boolean primary,
            Boolean autoIncrement) {
        this.columnName = name;
        this.dataType = dataType;
        this.nullable = nullable;
        this.primaryKey = primary;
        this.defaultValue = defaultValue;
        this.autoIncrement = autoIncrement;
    }
}
