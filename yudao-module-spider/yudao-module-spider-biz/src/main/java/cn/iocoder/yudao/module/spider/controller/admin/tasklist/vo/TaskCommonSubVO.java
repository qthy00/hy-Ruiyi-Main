package cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-03 17:49
 **/
@Data
public class TaskCommonSubVO {

    private Integer id;
    /**
     * 任务id
     */
    private Integer taskId;
    /**
     * 属性数组，JSON 格式 [{propertId: , valueId: }, {propertId: , valueId: }]
     */
    private String properties;
    /**
     * 状态
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Integer status;
    /**
     * 显示说明
     */
    private String name;
}
