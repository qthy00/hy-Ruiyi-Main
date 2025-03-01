package cn.iocoder.yudao.module.cms.dal.dataobject.words;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 敏感词 DO
 *
 * @author Lilia
 */
@TableName("cms_sensitive_word")
@KeySequence("cms_sensitive_word_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSensitiveWordDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 类型
     */
    private String type;
    /**
     * 词汇
     */
    private String word;
    /**
     * 替换词
     */
    private String replaceWord;
    /**
     * 备注
     */
    private String remark;

}