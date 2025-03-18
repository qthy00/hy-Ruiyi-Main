package cn.iocoder.yudao.module.search.dal.dataobject.word;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 搜索词统计 DO
 *
 * @author Lilia
 */
@TableName("search_word")
@KeySequence("search_word_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchWordDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 搜索词
     */
    private String word;
    /**
     * 历史总搜索次数
     */
    private Long searchTotal;
    /**
     * 置顶标识
     */
    private Long topFlag;
    /**
     * 置顶结束时间
     */
    private LocalDateTime topDate;
    /**
     * 来源标识，例如：cms:siteId
     */
    private String source;
    /**
     * 备注
     */
    private String remark;

}