package cn.iocoder.yudao.module.spider.dal.mysql.tasklist;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskRuleDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 任务规则 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface TaskRuleMapper extends BaseMapperX<TaskRuleDO> {

    default List<TaskRuleDO> selectListByTaskId(Integer taskId) {
        return selectList(new LambdaQueryWrapperX<TaskRuleDO>()
                .eqIfPresent(TaskRuleDO::getTaskId, taskId)
                .orderByAsc(TaskRuleDO::getSort));
    }

    default int deleteByTaskId(Integer taskId) {
        return delete(TaskRuleDO::getTaskId, taskId);
    }

}