package cn.iocoder.yudao.module.spider.service.tasklist;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.*;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import org.springframework.expression.spel.ast.ValueRef;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.*;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.spider.dal.mysql.tasklist.TaskListMapper;
import cn.iocoder.yudao.module.spider.dal.mysql.tasklist.TaskUrlMapper;
import cn.iocoder.yudao.module.spider.dal.mysql.tasklist.TaskRuleMapper;
import cn.iocoder.yudao.module.spider.dal.mysql.tasklist.TaskReleaseMapper;
import cn.iocoder.yudao.module.spider.dal.mysql.tasklist.TaskOtherMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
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
        insertSubTables(taskList.getId(), createReqVO);
        // 返回
        return taskList.getId();
    }

    private void insertSubTables(Integer taskId, TaskListSaveReqVO createReqVO) {
        // 插入子表，使用通用方法
        insertTaskSubTable(taskId, BeanUtils.toBean(createReqVO.getTaskUrls(), TaskUrlDO.class), taskUrlMapper::insertBatch, TaskUrlDO::setTaskId);
        insertTaskSubTable(taskId, BeanUtils.toBean(createReqVO.getTaskRules(), TaskRuleDO.class), taskRuleMapper::insertBatch, TaskRuleDO::setTaskId);
        insertTaskSubTable(taskId, BeanUtils.toBean(createReqVO.getTaskReleases(), TaskReleaseDO.class), taskReleaseMapper::insertBatch, TaskReleaseDO::setTaskId);
        insertTaskSubTable(taskId, BeanUtils.toBean(createReqVO.getTaskOthers(), TaskOtherDO.class), taskOtherMapper::insertBatch, TaskOtherDO::setTaskId);
    }

    private <T> void insertTaskSubTable(Integer taskId, List<T> list, Consumer<List<T>> insertFunction, BiConsumer<T, Integer> setTaskIdFunction) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        // 设置 taskId
        list.forEach(o -> setTaskIdFunction.accept(o, taskId));
        // 执行批量插入
        insertFunction.accept(list);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTaskList(TaskListSaveReqVO updateReqVO) {
        // 校验存在
        validateTaskListExists(updateReqVO.getId());
        // 更新主表
        TaskListDO updateObj = BeanUtils.toBean(updateReqVO, TaskListDO.class);
        taskListMapper.updateById(updateObj);
        // 更新子表
        updateSubTables(updateReqVO);
    }

    private void updateSubTables(TaskListSaveReqVO updateReqVO) {
        // 更新子表，使用通用方法
        updateTaskSubTable(updateReqVO.getId(), updateReqVO.getTaskUrls(), taskUrlMapper::selectListByTaskId, taskUrlMapper::insertBatch, taskUrlMapper::updateBatch, taskUrlMapper::deleteBatchIds, TaskUrlDO::setTaskId, TaskUrlDO.class);
        updateTaskSubTable(updateReqVO.getId(), updateReqVO.getTaskRules(), taskRuleMapper::selectListByTaskId, taskRuleMapper::insertBatch, taskRuleMapper::updateBatch, taskRuleMapper::deleteBatchIds, TaskRuleDO::setTaskId, TaskRuleDO.class);
        updateTaskSubTable(updateReqVO.getId(), updateReqVO.getTaskReleases(), taskReleaseMapper::selectListByTaskId, taskReleaseMapper::insertBatch, taskReleaseMapper::updateBatch, taskReleaseMapper::deleteBatchIds, TaskReleaseDO::setTaskId, TaskReleaseDO.class);
        updateTaskSubTable(updateReqVO.getId(), updateReqVO.getTaskOthers(), taskOtherMapper::selectListByTaskId, taskOtherMapper::insertBatch, taskOtherMapper::updateBatch, taskOtherMapper::deleteBatchIds, TaskOtherDO::setTaskId, TaskOtherDO.class);
    }

    private <T extends Identifiable, V> void updateTaskSubTable(Integer taskId,
                                                                List<V> newList,
                                                                Function<Integer, List<T>> selectOldList,
                                                                Consumer<List<T>> insertBatch,
                                                                Consumer<List<T>> updateBatch,
                                                                Consumer<List<Integer>> deleteBatchIds,
                                                                BiConsumer<T, Integer> setTaskIdFunction,
                                                                Class<T> clazz) {

        // 查询旧数据
        List<T> oldList = selectOldList.apply(taskId);

        // 对比新旧数据，获得添加、更新、删除列表
        List<T> newDataList = BeanUtils.toBean(newList, clazz);
        newDataList.forEach(o -> setTaskIdFunction.accept(o, taskId));

        // 通过 diffList 得到增删改的列表
        List<List<T>> diffList = diffList(oldList, newDataList, (oldVal, newVal) -> oldVal.getId().equals(newVal.getId()));

        // 插入新数据
        if (CollUtil.isNotEmpty(diffList.getFirst())) {
            insertBatch.accept(diffList.getFirst());
        }

        // 更新已有数据
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            updateBatch.accept(diffList.get(1));
        }

        // 删除旧数据
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            List<Integer> deleteIds = convertList(diffList.get(2), T::getId);
            deleteBatchIds.accept(deleteIds);
        }
    }


    //private void updateSubTables(TaskListSaveReqVO updateReqVO) {
    //    // 更新子表，使用通用方法
    //    updateTaskSubTable("taskUrls", updateReqVO.getId(), BeanUtils.toBean(updateReqVO.getTaskUrls(), TaskUrlDO.class));
    //    updateTaskSubTable("taskRules", updateReqVO.getId(), BeanUtils.toBean(updateReqVO.getTaskRules(), TaskRuleDO.class));
    //    updateTaskSubTable("taskRelease", updateReqVO.getId(), BeanUtils.toBean(updateReqVO.getTaskReleases(), TaskReleaseDO.class));
    //    updateTaskSubTable("taskOthers", updateReqVO.getId(), BeanUtils.toBean(updateReqVO.getTaskOthers(), TaskOtherDO.class));
    //}
    //
    //private <T> void updateTaskSubTable(String type, Integer taskId, List<T> list) {
    //    // 1. 对比新老数据，获得添加、删除、修改的列表
    //    List<TaskCommonSubVO> oldList = switch (type) {
    //        case "taskUrls" -> BeanUtils.toBean(taskUrlMapper.selectListByTaskId(taskId), TaskCommonSubVO.class);
    //        case "taskRules" -> BeanUtils.toBean(taskRuleMapper.selectListByTaskId(taskId), TaskCommonSubVO.class);
    //        case "taskRelease" -> BeanUtils.toBean(taskReleaseMapper.selectListByTaskId(taskId), TaskCommonSubVO.class);
    //        case "taskOthers" -> BeanUtils.toBean(taskOtherMapper.selectListByTaskId(taskId), TaskCommonSubVO.class);
    //        default -> null;
    //    };
    //    List<TaskCommonSubVO> newList = BeanUtils.toBean(list, TaskCommonSubVO.class);
    //
    //    if (oldList != null) {
    //        List<List<TaskCommonSubVO>> diffList = diffList(oldList, newList, (oldVal, newVal) -> oldVal.getId().equals(newVal.getId()));
    //        if (CollUtil.isNotEmpty(diffList.getFirst())) {
    //            switch (type) {
    //                case "taskUrls" ->
    //                        insertTaskSubTable(taskId, BeanUtils.toBean(diffList.getFirst(), TaskUrlDO.class), taskUrlMapper::insertBatch, TaskUrlDO::setTaskId);
    //                case "taskRules" ->
    //                        insertTaskSubTable(taskId, BeanUtils.toBean(diffList.getFirst(), TaskRuleDO.class), taskRuleMapper::insertBatch, TaskRuleDO::setTaskId);
    //                case "taskRelease" ->
    //                        insertTaskSubTable(taskId, BeanUtils.toBean(diffList.getFirst(), TaskReleaseDO.class), taskReleaseMapper::insertBatch, TaskReleaseDO::setTaskId);
    //                case "taskOthers" ->
    //                        insertTaskSubTable(taskId, BeanUtils.toBean(diffList.getFirst(), TaskOtherDO.class), taskOtherMapper::insertBatch, TaskOtherDO::setTaskId);
    //            }
    //        }
    //        if (CollUtil.isNotEmpty(diffList.get(1))) {
    //            switch (type) {
    //                case "taskUrls" -> taskUrlMapper.updateBatch(BeanUtils.toBean(diffList.get(1), TaskUrlDO.class));
    //                case "taskRules" -> taskRuleMapper.updateBatch(BeanUtils.toBean(diffList.get(1), TaskRuleDO.class));
    //                case "taskRelease" -> taskReleaseMapper.updateBatch(BeanUtils.toBean(diffList.get(1), TaskReleaseDO.class));
    //                case "taskOthers" -> taskOtherMapper.updateBatch(BeanUtils.toBean(diffList.get(1), TaskOtherDO.class));
    //            }
    //        }
    //        if (CollUtil.isNotEmpty(diffList.get(2))) {
    //            switch (type) {
    //                case "taskUrls" -> taskUrlMapper.deleteBatchIds(convertList(diffList.get(2), TaskCommonSubVO::getId));
    //                case "taskRules" -> taskRuleMapper.deleteBatchIds(convertList(diffList.get(2), TaskCommonSubVO::getId));
    //                case "taskRelease" -> taskReleaseMapper.deleteBatchIds(convertList(diffList.get(2), TaskCommonSubVO::getId));
    //                case "taskOthers" -> taskOtherMapper.deleteBatchIds(convertList(diffList.get(2), TaskCommonSubVO::getId));
    //            }
    //        }
    //    }
    //}


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTaskList(Integer id) {
        // 校验存在
        validateTaskListExists(id);
        // 删除
        taskListMapper.deleteById(id);
        // 删除子表
        deleteSubTables(id);
    }

    private void deleteSubTables(Integer taskId) {
        deleteTaskSubTable(taskId, taskUrlMapper::deleteByTaskId);
        deleteTaskSubTable(taskId, taskRuleMapper::deleteByTaskId);
        deleteTaskSubTable(taskId, taskReleaseMapper::deleteByTaskId);
        deleteTaskSubTable(taskId, taskOtherMapper::deleteByTaskId);
    }

    private void deleteTaskSubTable(Integer taskId, Consumer<Integer> deleteFunction) {
        deleteFunction.accept(taskId);
    }

    private void validateTaskListExists(Integer id) {
        if (taskListMapper.selectById(id) == null) {
            throw exception(TASK_LIST_NOT_EXISTS);
        }
    }

    @Override
    public TaskListRespVO getTaskList(Integer id) {
        TaskListDO taskListDO = taskListMapper.selectById(id);
        TaskListRespVO respVO = BeanUtils.toBean(taskListDO, TaskListRespVO.class);
        if (taskListDO != null) {
            respVO.setTaskUrls(taskUrlMapper.selectListByTaskId(respVO.getId()));
            respVO.setTaskRules(taskRuleMapper.selectListByTaskId(respVO.getId()));
            respVO.setTaskReleases(taskReleaseMapper.selectListByTaskId(respVO.getId()));
            respVO.setTaskOthers(taskOtherMapper.selectListByTaskId(respVO.getId()));
        }
        return respVO;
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

    // ==================== 子表（任务规则） ====================

    @Override
    public List<TaskRuleDO> getTaskRuleListByTaskId(Integer taskId) {
        return taskRuleMapper.selectListByTaskId(taskId);
    }
    // ==================== 子表（发布规则） ====================

    @Override
    public List<TaskReleaseDO> getTaskReleaseListByTaskId(Integer taskId) {
        return taskReleaseMapper.selectListByTaskId(taskId);
    }
    // ==================== 子表（其他设置） ====================

    @Override
    public List<TaskOtherDO> getTaskOtherListByTaskId(Integer taskId) {
        return taskOtherMapper.selectListByTaskId(taskId);
    }

}