package cn.iocoder.yudao.module.spider.dal.mysql.taskrule;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskrule.TaskRuleDO;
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