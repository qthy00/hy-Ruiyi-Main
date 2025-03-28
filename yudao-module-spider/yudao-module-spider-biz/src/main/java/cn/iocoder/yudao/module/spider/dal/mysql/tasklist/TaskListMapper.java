package cn.iocoder.yudao.module.spider.dal.mysql.tasklist;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskListDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.*;

import java.util.List;

/**
 * 任务列表 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface TaskListMapper extends BaseMapperX<TaskListDO> {

    default PageResult<TaskListDO> selectPage(TaskListPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TaskListDO>()
                .betweenIfPresent(TaskListDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(TaskListDO::getStatus, reqVO.getStatus())
                .likeIfPresent(TaskListDO::getTaskName, reqVO.getTaskName())
                .betweenIfPresent(TaskListDO::getDataVolume, reqVO.getDataVolume())
                .eqIfPresent(TaskListDO::getTaskUrl, reqVO.getTaskUrl())
                .eqIfPresent(TaskListDO::getTaskText, reqVO.getTaskText())
                .orderByDesc(TaskListDO::getId));
    }


    default List<TaskListDO> selectList(TaskListPageReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<TaskListDO>()
                .eqIfPresent(TaskListDO::getStatus, reqVO.getStatus())
                .orderByDesc(TaskListDO::getId));
    }

}