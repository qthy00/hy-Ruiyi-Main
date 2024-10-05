package cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.mysql.tasklist;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskRuleDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 任务规则 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface TaskRuleMapper extends BaseMapperX<TaskRuleDO> {

    default List<TaskRuleDO> selectListByTaskId(Integer taskId) {
        return selectList(TaskRuleDO::getTaskId, taskId);
    }

    default int deleteByTaskId(Integer taskId) {
        return delete(TaskRuleDO::getTaskId, taskId);
    }

}