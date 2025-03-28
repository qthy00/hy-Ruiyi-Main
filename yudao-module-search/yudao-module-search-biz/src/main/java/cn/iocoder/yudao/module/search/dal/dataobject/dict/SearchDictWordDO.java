package cn.iocoder.yudao.module.search.dal.dataobject.dict;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 自定义词词库 DO
 *
 * @author Lilia
 */
@TableName("search_dict_word")
@KeySequence("search_dict_word_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchDictWordDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 类型（WORD,STOP）
     */
    private String wordType;
    /**
     * 自定义词
     */
    private String word;
    /**
     * 备注
     */
    private String remark;

}