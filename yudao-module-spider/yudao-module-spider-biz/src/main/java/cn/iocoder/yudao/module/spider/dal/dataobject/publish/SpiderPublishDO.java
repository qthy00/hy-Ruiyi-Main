package cn.iocoder.yudao.module.spider.dal.dataobject.publish;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 发布规则 DO
 *
 * @author 叶福东
 */
@TableName("spider_task_release")
@KeySequence("spider_task_release_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpiderPublishDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Integer id;
    /**
     * 关联任务id
     */
    private Integer taskIds;
    /**
     * 发布名称
     */
    private String name;
    /**
     * 发布模型：1数据库、2web接口、3本地文件
     */
    private Integer model;
    /**
     * 是否为默认数据源
     */
    private Integer defaultDb;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 参数数组
     */
    private String properties;
    /**
     * 数据源配置ID
     */
    private Integer dataSourceConfigId;
    /**
     * 数据表名
     */
    private String tableName;
    /**
     * 文件类型
     */
    private Integer fileType;

}