package cn.iocoder.yudao.module.search.dal.dataobject.stat;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 搜索词小时统计数据 DO
 *
 * @author Lilia
 */
@TableName("search_word_hour_stat")
@KeySequence("search_word_hour_stat_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchWordHourStatDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 统计周期，格式：yyyyMMddHH
     */
    private String hour;
    /**
     * 搜索词ID
     */
    private Long wordId;
    /**
     * 搜索词（冗余）
     */
    private String word;
    /**
     * 检索次数
     */
    private Long searchCount;

}