package cn.iocoder.yudao.module.spider.service.tasklist;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.*;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskListDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskurl.TaskUrlDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskrule.TaskRuleDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskrelease.TaskReleaseDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskother.TaskOtherDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.spider.dal.mysql.tasklist.TaskListMapper;
import cn.iocoder.yudao.module.spider.dal.mysql.taskurl.TaskUrlMapper;
import cn.iocoder.yudao.module.spider.dal.mysql.taskrule.TaskRuleMapper;
import cn.iocoder.yudao.module.spider.dal.mysql.taskrelease.TaskReleaseMapper;
import cn.iocoder.yudao.module.spider.dal.mysql.taskother.TaskOtherMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.spider.enums.ErrorCodeConstants.*;

/**
 * 任务列表 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class TaskListServiceImpl implements TaskListService {

    @Resource
    private TaskListMapper taskListMapper;
    @Resource
    private TaskUrlMapper taskUrlMapper;
    @Resource
    private TaskRuleMapper taskRuleMapper;
    @Resource
    private TaskReleaseMapper taskReleaseMapper;
    @Resource
    private TaskOtherMapper taskOtherMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer createTaskList(TaskListSaveReqVO createReqVO) {
        // 插入
        TaskListDO taskList = BeanUtils.toBean(createReqVO, TaskListDO.class);
        taskListMapper.insert(taskList);

        // 插入子表
        createTaskUrlList(taskList.getId(), createReqVO.getTaskUrls());
        createTaskRuleList(taskList.getId(), createReqVO.getTaskRules());
        createTaskReleaseList(taskList.getId(), createReqVO.getTaskReleases());
        createTaskOtherList(taskList.getId(), createReqVO.getTaskOthers());
        // 返回
        return taskList.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTaskList(TaskListSaveReqVO updateReqVO) {
        // 校验存在
        validateTaskListExists(updateReqVO.getId());
        // 更新
        TaskListDO updateObj = BeanUtils.toBean(updateReqVO, TaskListDO.class);
        taskListMapper.updateById(updateObj);

        // 更新子表
        updateTaskUrlList(updateReqVO.getId(), updateReqVO.getTaskUrls());
        updateTaskRuleList(updateReqVO.getId(), updateReqVO.getTaskRules());
        updateTaskReleaseList(updateReqVO.getId(), updateReqVO.getTaskReleases());
        updateTaskOtherList(updateReqVO.getId(), updateReqVO.getTaskOthers());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTaskList(Integer id) {
        // 校验存在
        validateTaskListExists(id);
        // 删除
        taskListMapper.deleteById(id);

        // 删除子表
        deleteTaskUrlByTaskId(id);
        deleteTaskRuleByTaskId(id);
        deleteTaskReleaseByTaskId(id);
        deleteTaskOtherByTaskId(id);
    }

    private void validateTaskListExists(Integer id) {
        if (taskListMapper.selectById(id) == null) {
            throw exception(TASK_LIST_NOT_EXISTS);
        }
    }

    @Override
    public TaskListDO getTaskList(Integer id) {
        return taskListMapper.selectById(id);
    }

    @Override
    public PageResult<TaskListDO> getTaskListPage(TaskListPageReqVO pageReqVO) {
        return taskListMapper.selectPage(pageReqVO);
    }

    // ==================== 子表（链接规则） ====================

    @Override
    public List<TaskUrlDO> getTaskUrlListByTaskId(Integer taskId) {
        return taskUrlMapper.selectListByTaskId(taskId);
    }

    private void createTaskUrlList(Integer taskId, List<TaskUrlDO> list) {
        list.forEach(o -> o.setTaskId(taskId));
        taskUrlMapper.insertBatch(list);
    }

    private void updateTaskUrlList(Integer taskId, List<TaskUrlDO> list) {
        deleteTaskUrlByTaskId(taskId);
		list.forEach(o -> o.setId(null).setUpdater(null).setUpdateTime(null)); // 解决更新情况下：1）id 冲突；2）updateTime 不更新
        createTaskUrlList(taskId, list);
    }

    private void deleteTaskUrlByTaskId(Integer taskId) {
        taskUrlMapper.deleteByTaskId(taskId);
    }

    // ==================== 子表（任务规则） ====================

    @Override
    public List<TaskRuleDO> getTaskRuleListByTaskId(Integer taskId) {
        return taskRuleMapper.selectListByTaskId(taskId);
    }

    private void createTaskRuleList(Integer taskId, List<TaskRuleDO> list) {
        list.forEach(o -> o.setTaskId(taskId));
        taskRuleMapper.insertBatch(list);
    }

    private void updateTaskRuleList(Integer taskId, List<TaskRuleDO> list) {
        deleteTaskRuleByTaskId(taskId);
		list.forEach(o -> o.setId(null).setUpdater(null).setUpdateTime(null)); // 解决更新情况下：1）id 冲突；2）updateTime 不更新
        createTaskRuleList(taskId, list);
    }

    private void deleteTaskRuleByTaskId(Integer taskId) {
        taskRuleMapper.deleteByTaskId(taskId);
    }

    // ==================== 子表（发布规则） ====================

    @Override
    public List<TaskReleaseDO> getTaskReleaseListByTaskId(Integer taskId) {
        return taskReleaseMapper.selectListByTaskId(taskId);
    }

    private void createTaskReleaseList(Integer taskId, List<TaskReleaseDO> list) {
        list.forEach(o -> o.setTaskId(taskId));
        taskReleaseMapper.insertBatch(list);
    }

    private void updateTaskReleaseList(Integer taskId, List<TaskReleaseDO> list) {
        deleteTaskReleaseByTaskId(taskId);
		list.forEach(o -> o.setId(null).setUpdater(null).setUpdateTime(null)); // 解决更新情况下：1）id 冲突；2）updateTime 不更新
        createTaskReleaseList(taskId, list);
    }

    private void deleteTaskReleaseByTaskId(Integer taskId) {
        taskReleaseMapper.deleteByTaskId(taskId);
    }

    // ==================== 子表（其他设置） ====================

    @Override
    public List<TaskOtherDO> getTaskOtherListByTaskId(Integer taskId) {
        return taskOtherMapper.selectListByTaskId(taskId);
    }

    @Override
    public Integer createTaskUrlRule(TaskUrlRuleSaveReqVO createReqVO) {

        return null;
    }

    private void createTaskOtherList(Integer taskId, List<TaskOtherDO> list) {
        list.forEach(o -> o.setTaskId(taskId));
        taskOtherMapper.insertBatch(list);
    }

    private void updateTaskOtherList(Integer taskId, List<TaskOtherDO> list) {
        deleteTaskOtherByTaskId(taskId);
		list.forEach(o -> o.setId(null).setUpdater(null).setUpdateTime(null)); // 解决更新情况下：1）id 冲突；2）updateTime 不更新
        createTaskOtherList(taskId, list);
    }

    private void deleteTaskOtherByTaskId(Integer taskId) {
        taskOtherMapper.deleteByTaskId(taskId);
    }

}