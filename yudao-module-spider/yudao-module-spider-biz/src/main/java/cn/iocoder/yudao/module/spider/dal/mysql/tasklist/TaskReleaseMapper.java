package cn.iocoder.yudao.module.spider.dal.mysql.taskrelease;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskrelease.TaskReleaseDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布规则 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface TaskReleaseMapper extends BaseMapperX<TaskReleaseDO> {

    default List<TaskReleaseDO> selectListByTaskId(Integer taskId) {
        return selectList(TaskReleaseDO::getTaskId, taskId);
    }

    default int deleteByTaskId(Integer taskId) {
        return delete(TaskReleaseDO::getTaskId, taskId);
    }

}