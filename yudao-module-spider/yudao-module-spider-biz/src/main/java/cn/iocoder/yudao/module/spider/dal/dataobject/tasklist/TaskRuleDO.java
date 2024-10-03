package cn.iocoder.yudao.module.spider.dal.dataobject.tasklist;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 任务规则 DO
 *
 * @author 叶福东
 */
@TableName("spider_task_rule")
@KeySequence("spider_task_rule_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskRuleDO extends BaseDO implements Identifiable{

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
     * 规则字段名
     */
    private String name;
    /**
     * 属性数组，JSON 格式 [{propertId: , valueId: }, {propertId: , valueId: }]
     */
    private String properties;
    /**
     * 执行顺序
     */
    private Integer sort;
    /**
     * 状态
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Integer status;


    @Override
    public Integer getId() {
        return this.id;
    }

}