package cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.mysql.tasklist;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskOtherDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 其他设置 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface TaskOtherMapper extends BaseMapperX<TaskOtherDO> {

    default List<TaskOtherDO> selectListByTaskId(Integer taskId) {
        return selectList(TaskOtherDO::getTaskId, taskId);
    }

    default int deleteByTaskId(Integer taskId) {
        return delete(TaskOtherDO::getTaskId, taskId);
    }

}