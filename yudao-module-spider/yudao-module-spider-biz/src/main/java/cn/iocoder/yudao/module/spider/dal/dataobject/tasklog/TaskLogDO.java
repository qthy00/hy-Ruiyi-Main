package cn.iocoder.yudao.module.spider.dal.dataobject.tasklog;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 采集记录 DO
 *
 * @author 叶福东
 */
@TableName("spider_task_log")
@KeySequence("spider_task_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskLogDO extends BaseDO {

    /**
     * 用户类型 - 系统
     *
     */
    public static final Integer USER_TYPE_SYSTEM = 0;
    /**
     * 用户编号 - 系统
     */
    public static final Long USER_ID_SYSTEM = 0L;

    /**
     * 索引id
     */
    @TableId
    private Integer id;
    /**
     * 任务id
     */
    private Integer taskId;
    /**
     * 目标url地址
     */
    private String url;
    /**
     * 是否已采集-0则未采集，1则已采集
     */
    private Boolean collected;
    /**
     * 是否已发布-0则未发布，1则已发布
     */
    private Boolean published;
    /**
     * 采集具体数据-json
     */
    private String data;

}