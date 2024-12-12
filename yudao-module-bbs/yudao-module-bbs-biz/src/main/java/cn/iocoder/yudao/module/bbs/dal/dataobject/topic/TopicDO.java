package cn.iocoder.yudao.module.bbs.dal.dataobject.topic;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 论坛话题 DO
 *
 * @author Lilia
 */
@TableName("bbs_topic")
@KeySequence("bbs_topic_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 话题
     */
    private String topic;

    /**
     * 描述
     */
    private String description;

    /**
     * 浏览量
     */
    private Long viewCount;
    /**
     * 相关帖子量
     */
    private Long postCount;

    /**
     * 虚拟浏览量
     */
    private Long virtualView;

    /**
     * 排序
     */
    private Integer sort;

    private Integer status;

}