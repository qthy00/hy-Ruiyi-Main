package cn.iocoder.yudao.module.spider.dal.mysql.taskother;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskother.TaskOtherDO;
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