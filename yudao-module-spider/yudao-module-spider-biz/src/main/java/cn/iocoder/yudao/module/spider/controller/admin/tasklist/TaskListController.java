package cn.iocoder.yudao.module.spider.controller.admin.tasklist;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.*;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskListDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskurl.TaskUrlDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskrule.TaskRuleDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskrelease.TaskReleaseDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.taskother.TaskOtherDO;
import cn.iocoder.yudao.module.spider.service.tasklist.TaskListService;

@Tag(name = "管理后台 - 任务列表")
@RestController
@RequestMapping("/spider/task-list")
@Validated
public class TaskListController {

    @Resource
    private TaskListService taskListService;

    @PostMapping("/create")
    @Operation(summary = "创建任务列表")
    @PreAuthorize("@ss.hasPermission('spider:task-list:create')")
    public CommonResult<Integer> createTaskList(@Valid @RequestBody TaskListSaveReqVO createReqVO) {
        return success(taskListService.createTaskList(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新任务列表")
    @PreAuthorize("@ss.hasPermission('spider:task-list:update')")
    public CommonResult<Boolean> updateTaskList(@Valid @RequestBody TaskListSaveReqVO updateReqVO) {
        taskListService.updateTaskList(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除任务列表")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('spider:task-list:delete')")
    public CommonResult<Boolean> deleteTaskList(@RequestParam("id") Integer id) {
        taskListService.deleteTaskList(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得任务列表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('spider:task-list:query')")
    public CommonResult<TaskListRespVO> getTaskList(@RequestParam("id") Integer id) {
        TaskListDO taskList = taskListService.getTaskList(id);
        return success(BeanUtils.toBean(taskList, TaskListRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得任务列表分页")
    @PreAuthorize("@ss.hasPermission('spider:task-list:query')")
    public CommonResult<PageResult<TaskListRespVO>> getTaskListPage(@Valid TaskListPageReqVO pageReqVO) {
        PageResult<TaskListDO> pageResult = taskListService.getTaskListPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TaskListRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出任务列表 Excel")
    @PreAuthorize("@ss.hasPermission('spider:task-list:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTaskListExcel(@Valid TaskListPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TaskListDO> list = taskListService.getTaskListPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "任务列表.xls", "数据", TaskListRespVO.class,
                        BeanUtils.toBean(list, TaskListRespVO.class));
    }

    // ==================== 子表（链接规则） ====================

    @GetMapping("/task-url/list-by-task-id")
    @Operation(summary = "获得链接规则列表")
    @Parameter(name = "taskId", description = "任务id")
    @PreAuthorize("@ss.hasPermission('spider:task-list:query')")
    public CommonResult<List<TaskUrlDO>> getTaskUrlListByTaskId(@RequestParam("taskId") Integer taskId) {
        return success(taskListService.getTaskUrlListByTaskId(taskId));
    }

    @PostMapping("/task-url/create")
    @Operation(summary = "创建任务列表")
    @PreAuthorize("@ss.hasPermission('spider:task-list:create')")
    public CommonResult<Integer> createTaskUrlRule(@Valid @RequestBody TaskUrlRuleSaveReqVO createReqVO) {
        return success(taskListService.createTaskUrlRule(createReqVO));
    }

    // ==================== 子表（任务规则） ====================

    @GetMapping("/task-rule/list-by-task-id")
    @Operation(summary = "获得任务规则列表")
    @Parameter(name = "taskId", description = "任务id")
    @PreAuthorize("@ss.hasPermission('spider:task-list:query')")
    public CommonResult<List<TaskRuleDO>> getTaskRuleListByTaskId(@RequestParam("taskId") Integer taskId) {
        return success(taskListService.getTaskRuleListByTaskId(taskId));
    }

    // ==================== 子表（发布规则） ====================

    @GetMapping("/task-release/list-by-task-id")
    @Operation(summary = "获得发布规则列表")
    @Parameter(name = "taskId", description = "任务id")
    @PreAuthorize("@ss.hasPermission('spider:task-list:query')")
    public CommonResult<List<TaskReleaseDO>> getTaskReleaseListByTaskId(@RequestParam("taskId") Integer taskId) {
        return success(taskListService.getTaskReleaseListByTaskId(taskId));
    }

    // ==================== 子表（其他设置） ====================

    @GetMapping("/task-other/list-by-task-id")
    @Operation(summary = "获得其他设置列表")
    @Parameter(name = "taskId", description = "任务id")
    @PreAuthorize("@ss.hasPermission('spider:task-list:query')")
    public CommonResult<List<TaskOtherDO>> getTaskOtherListByTaskId(@RequestParam("taskId") Integer taskId) {
        return success(taskListService.getTaskOtherListByTaskId(taskId));
    }

}