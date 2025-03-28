package cn.iocoder.yudao.module.search.dal.dataobject.log;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 搜索日志 DO
 *
 * @author Lilia
 */
@TableName("search_log")
@KeySequence("search_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchLogDO extends BaseDO {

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
     * Header:UserAgent
     */
    private String userAgent;
    /**
     * IP地址
     */
    private String ip;
    /**
     * Header:Referer
     */
    private String referer;
    /**
     * 搜索客户端类型
     */
    private String clientType;
    /**
     * 来源
     */
    private String source;
    /**
     * 属地
     */
    private String location;

}