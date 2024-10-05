package cn.iocoder.yudao.module.spider.service.tasklist;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.*;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskListDO;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskUrlDO;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskRuleDO;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskReleaseDO;
import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskOtherDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 任务列表 Service 接口
 *
 * @author 叶福东
 */
public interface TaskListService {

    /**
     * 创建任务列表
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createTaskList(@Valid TaskListSaveReqVO createReqVO);

    /**
     * 更新任务列表
     *
     * @param updateReqVO 更新信息
     */
    void updateTaskList(@Valid TaskListSaveReqVO updateReqVO);

    /**
     * 删除任务列表
     *
     * @param id 编号
     */
    void deleteTaskList(Integer id);

    /**
     * 获得任务列表
     *
     * @param id 编号
     * @return 任务列表
     */
    TaskListRespVO getTaskList(Integer id);

    /**
     * 获得任务列表分页
     *
     * @param pageReqVO 分页查询
     * @return 任务列表分页
     */
    PageResult<TaskListDO> getTaskListPage(TaskListPageReqVO pageReqVO);

    // ==================== 子表（链接规则） ====================

    /**
     * 获得链接规则列表
     *
     * @param taskId 任务id
     * @return 链接规则列表
     */
    List<TaskUrlDO> getTaskUrlListByTaskId(Integer taskId);

    // ==================== 子表（任务规则） ====================

    /**
     * 获得任务规则列表
     *
     * @param taskId 任务id
     * @return 任务规则列表
     */
    List<TaskRuleDO> getTaskRuleListByTaskId(Integer taskId);

    // ==================== 子表（发布规则） ====================

    /**
     * 获得发布规则列表
     *
     * @param taskId 任务id
     * @return 发布规则列表
     */
    List<TaskReleaseDO> getTaskReleaseListByTaskId(Integer taskId);

    // ==================== 子表（其他设置） ====================

    /**
     * 获得其他设置列表
     *
     * @param taskId 任务id
     * @return 其他设置列表
     */
    List<TaskOtherDO> getTaskOtherListByTaskId(Integer taskId);

}