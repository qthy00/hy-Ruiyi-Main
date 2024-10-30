package cn.iocoder.yudao.module.spider.service.tasklog;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo.*;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklog.TaskLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.spider.dal.mysql.tasklog.TaskLogMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.*;

/**
 * 采集记录 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class TaskLogServiceImpl implements TaskLogService {

    @Resource
    private TaskLogMapper taskLogMapper;

    @Override
    public Integer createTaskLog(TaskLogSaveReqVO createReqVO) {
        // 插入
        TaskLogDO taskLog = BeanUtils.toBean(createReqVO, TaskLogDO.class);
        taskLogMapper.insert(taskLog);
        // 返回
        return taskLog.getId();
    }

    @Override
    public void updateTaskLog(TaskLogSaveReqVO updateReqVO) {
        // 校验存在
        validateTaskLogExists(updateReqVO.getId());
        // 更新
        TaskLogDO updateObj = BeanUtils.toBean(updateReqVO, TaskLogDO.class);
        taskLogMapper.updateById(updateObj);
    }

    @Override
    public void deleteTaskLog(Integer id) {
        // 校验存在
        validateTaskLogExists(id);
        // 删除
        taskLogMapper.deleteById(id);
    }

    private void validateTaskLogExists(Integer id) {
        if (taskLogMapper.selectById(id) == null) {
            throw exception(TASK_LOG_NOT_EXISTS);
        }
    }

    @Override
    public TaskLogDO getTaskLog(Integer id) {
        return taskLogMapper.selectById(id);
    }

    @Override
    public PageResult<TaskLogDO> getTaskLogPage(TaskLogPageReqVO pageReqVO) {
        return taskLogMapper.selectPage(pageReqVO);
    }

}