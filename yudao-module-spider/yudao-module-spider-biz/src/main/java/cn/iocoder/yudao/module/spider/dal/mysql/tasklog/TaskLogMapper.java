package cn.iocoder.yudao.module.spider.dal.mysql.tasklog;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklog.TaskLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo.*;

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
                .eqIfPresent(TaskLogDO::getUrl, reqVO.getUrl())
                .eqIfPresent(TaskLogDO::getCollected, reqVO.getCollected())
                .eqIfPresent(TaskLogDO::getPublished, reqVO.getPublished())
                .eqIfPresent(TaskLogDO::getData, reqVO.getData())
                .betweenIfPresent(TaskLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TaskLogDO::getId));
    }

}