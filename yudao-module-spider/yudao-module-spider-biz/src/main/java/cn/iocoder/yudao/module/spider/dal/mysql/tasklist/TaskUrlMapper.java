package cn.iocoder.yudao.module.spider.dal.mysql.tasklist;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskUrlDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 链接规则 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface TaskUrlMapper extends BaseMapperX<TaskUrlDO> {

    default List<TaskUrlDO> selectListByTaskId(Integer taskId) {
        return selectList(TaskUrlDO::getTaskId, taskId);
    }

    default int deleteByTaskId(Integer taskId) {
        return delete(TaskUrlDO::getTaskId, taskId);
    }

}