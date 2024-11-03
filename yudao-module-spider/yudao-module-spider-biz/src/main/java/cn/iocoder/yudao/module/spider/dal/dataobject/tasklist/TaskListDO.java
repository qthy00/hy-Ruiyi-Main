package cn.iocoder.yudao.module.spider.dal.dataobject.tasklist;

import cn.iocoder.yudao.module.spider.enums.CollectionStatus;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.glassfish.jaxb.core.v2.TODO;

import java.util.List;

/**
 * 任务列表 DO
 *
 * @author 叶福东
 */
@TableName("spider_task_list")
@KeySequence("spider_task_list_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskListDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Integer id;
    /**
     * 状态
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Integer status;
    /**
     * 任务名称
     */
    private String taskName;
    /**
     * 已采集量
     */
    private Integer dataVolume;
    /**
     * 入口链接
     */
    private String taskUrl;
    /**
     * 任务说明
     */
    private String taskText;
    /**
     * 发布规则
     */
    private String publishRules;

    /**
     * 采集状态
     */
    private Integer collectionStatus;

    /**
     * 采集失败链接
     */
    private String failedUrls;

    /**
     * 采集进度索引
     */
    private String progressIndex;

}