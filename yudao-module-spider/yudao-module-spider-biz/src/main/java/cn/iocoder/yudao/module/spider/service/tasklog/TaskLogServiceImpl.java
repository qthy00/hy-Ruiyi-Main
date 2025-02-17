package cn.iocoder.yudao.module.spider.service.tasklog;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.spider.controller.admin.task.vo.SpiderTaskTestRespVO;
import cn.iocoder.yudao.module.spider.utils.StringUtils;
import com.alibaba.fastjson.JSON;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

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
    public void createBatchTaskLog(List<TaskLogDO> createList) {
        if(CollUtil.isEmpty(createList)){
            return;
        }
        taskLogMapper.insertBatch(createList);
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
    public PageResult<TaskLogRespVO> getTaskLogPage(TaskLogPageReqVO pageReqVO) {
        // 查询分页结果
        PageResult<TaskLogDO> pageResult = taskLogMapper.selectPage(pageReqVO);
        // 批量转换 PageResult 中的列表对象类型
        List<TaskLogRespVO> convertedList = pageResult.getList().stream()
                .map(taskLogDO -> {
                    TaskLogRespVO respVO = BeanUtils.toBean(taskLogDO, TaskLogRespVO.class);
                    List<SpiderTaskTestRespVO> vos = JSON.parseArray(taskLogDO.getData(), SpiderTaskTestRespVO.class);
                    respVO.setResults(vos);
                    return respVO;
                })
                .collect(Collectors.toList());

        return new PageResult<>(convertedList, pageResult.getTotal());
    }

    @Override
    public TaskLogDO selectTaskLogByTaskIdAndUrl(Integer taskId, String url) {
        return taskLogMapper.selectByTaskIdAndUrl(taskId, url);
    }

    @Override
    public List<TaskLogDO> selectListByTaskId(Integer taskId) {
        return taskLogMapper.selectListByTaskId(taskId);
    }

    @Override
    public void deleteTaskLogByTaskId(Integer taskId) {
        taskLogMapper.deleteByTaskId(taskId);
    }

    @Override
    public Long countByTaskId(Integer taskId) {
        return taskLogMapper.countByTaskId(taskId);
    }

}