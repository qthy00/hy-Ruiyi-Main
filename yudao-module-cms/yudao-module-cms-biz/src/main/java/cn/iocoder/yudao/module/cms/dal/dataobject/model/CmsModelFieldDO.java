package cn.iocoder.yudao.module.cms.dal.dataobject.modelfield;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 内容模型字段 DO
 *
 * @author Lilia
 */
@TableName("cms_model_field")
@KeySequence("cms_model_field_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsModelFieldDO extends BaseDO {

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
     * 字段名称
     */
    private String name;
    /**
     * 字段唯一标识编码
     */
    private String code;
    /**
     * 控件类型
     */
    private String controlType;
    /**
     * 对应数据库表字段名
     */
    private String fieldName;
    /**
     * 对应数据库表字段类型
     */
    private String fieldType;
    /**
     * 可选项配置
     */
    private String options;
    /**
     * 默认值
     */
    private String defaultValue;
    /**
     * 备注
     */
    private String remark;
    /**
     * 排序字段
     */
    private Long sortFlag;
    /**
     * 校验规则
     */
    private String validations;

}