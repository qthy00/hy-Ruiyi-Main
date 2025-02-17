package cn.iocoder.yudao.module.spider.dal.mysql.tasklog;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklog.TaskLogDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo.*;
import org.apache.ibatis.annotations.Param;

/**
 * 采集记录 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface TaskLogMapper extends BaseMapperX<TaskLogDO> {

    default PageResult<TaskLogDO> selectPage(TaskLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TaskLogDO>()
                .eqIfPresent(TaskLogDO::getTaskId, reqVO.getTaskId())
                .orderByDesc(TaskLogDO::getId));
    }

    default TaskLogDO selectByTaskIdAndUrl(Integer taskId, String url){
        return selectOne(new LambdaQueryWrapperX<TaskLogDO>()
                .eq(TaskLogDO::getTaskId, taskId)
                .eq(TaskLogDO::getUrl, url));
    }

    default List<TaskLogDO> selectListByTaskId(Integer taskId){
        return selectList(new LambdaQueryWrapperX<TaskLogDO>()
                .eq(TaskLogDO::getTaskId, taskId));
    }

    default void deleteByTaskId(Integer taskId){
        deleteByTaskIdPhysically(taskId);
    }

    @Delete("DELETE FROM spider_task_log WHERE task_id = #{taskId}")
    void deleteByTaskIdPhysically(@Param("taskId") Integer taskId);

    default Long countByTaskId(Integer taskId){
        return selectCount(new LambdaQueryWrapperX<TaskLogDO>()
                .eq(TaskLogDO::getTaskId, taskId));
    }
}