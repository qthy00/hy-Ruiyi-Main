package cn.iocoder.yudao.module.search.dal.dataobject.model;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 索引模型字段 DO
 *
 * @author Lilia
 */
@TableName("search_index_model_field")
@KeySequence("search_index_model_field_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchIndexModelFieldDO extends BaseDO {

    /**
     * 模型字段ID
     */
    @TableId
    private Long id;
    /**
     * 所属模型ID
     */
    private Long modelId;
    /**
     * 字段标签
     */
    private String fieldLabel;
    /**
     * 字段名
     */
    private String fieldName;
    /**
     * 是否主键
     */
    private Boolean primaryKey;
    /**
     * 字段类型
     */
    private String fieldType;
    /**
     * 备注
     */
    private String remark;
    /*
     * 字段权重
     */
    private Double weight;

    /*
     * 是否分词
     */
    private Boolean index;

    /*
     * 分词策略
     */
    private String analyzer;

}