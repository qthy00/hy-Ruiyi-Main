package cn.iocoder.yudao.module.spider.service.tasklog;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo.*;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklog.TaskLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 采集记录 Service 接口
 *
 * @author 叶福东
 */
public interface TaskLogService {

    /**
     * 创建采集记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createTaskLog(@Valid TaskLogSaveReqVO createReqVO);

    /**
     * 批量创建采集记录
     *
     * @param createList 待创建信息列表
     */
    void createBatchTaskLog(List<TaskLogDO> createList);

    /**
     * 更新采集记录
     *
     * @param updateReqVO 更新信息
     */
    void updateTaskLog(@Valid TaskLogSaveReqVO updateReqVO);

    /**
     * 删除采集记录
     *
     * @param id 编号
     */
    void deleteTaskLog(Integer id);

    /**
     * 获得采集记录
     *
     * @param id 编号
     * @return 采集记录
     */
    TaskLogDO getTaskLog(Integer id);

    /**
     * 获得采集记录分页
     *
     * @param pageReqVO 分页查询
     * @return 采集记录分页
     */
    PageResult<TaskLogRespVO> getTaskLogPage(TaskLogPageReqVO pageReqVO);

    TaskLogDO selectTaskLogByTaskIdAndUrl(Integer taskId, String url);

    List<TaskLogDO> selectListByTaskId(Integer taskId);

    void deleteTaskLogByTaskId(Integer taskId);

    Long countByTaskId(Integer taskId);
}