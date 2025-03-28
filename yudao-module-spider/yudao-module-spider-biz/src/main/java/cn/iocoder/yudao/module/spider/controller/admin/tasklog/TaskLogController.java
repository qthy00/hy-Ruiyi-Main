package cn.iocoder.yudao.module.spider.controller.admin.tasklog;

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

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.spider.controller.admin.tasklog.vo.*;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklog.TaskLogDO;
import cn.iocoder.yudao.module.spider.service.tasklog.TaskLogService;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-01 5:30
 **/

@Tag(name = "管理后台 - 采集记录")
@RestController
@RequestMapping("/spider/collection")
@Validated
public class TaskLogController {

    //@Resource
    //private TaskLogService taskLogService;
    //
    //@PutMapping("/update")
    //@Operation(summary = "更新采集记录")
    //@PreAuthorize("@ss.hasPermission('spider:task-log:update')")
    //public CommonResult<Boolean> updateTaskLog(@Valid @RequestBody TaskLogSaveReqVO updateReqVO) {
    //    taskLogService.updateTaskLog(updateReqVO);
    //    return success(true);
    //}
    //
    //@DeleteMapping("/delete")
    //@Operation(summary = "删除采集记录")
    //@Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('spider:task-log:delete')")
    //public CommonResult<Boolean> deleteTaskLog(@RequestParam("id") Integer id) {
    //    taskLogService.deleteTaskLog(id);
    //    return success(true);
    //}
    //
    //@DeleteMapping("/clear-data")
    //@Operation(summary = "根据任务Id删除记录")
    //@Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('spider:task-log:delete')")
    //public CommonResult<Boolean> deleteTaskLogByTaskId(@RequestParam("id") Integer taskId) {
    //    taskLogService.deleteTaskLogByTaskId(taskId);
    //    return success(true);
    //}
    //
    //@GetMapping("/get")
    //@Operation(summary = "获得采集记录")
    //@Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('spider:task-log:query')")
    //public CommonResult<TaskLogRespVO> getTaskLog(@RequestParam("id") Integer id) {
    //    TaskLogDO taskLog = taskLogService.getTaskLog(id);
    //    return success(BeanUtils.toBean(taskLog, TaskLogRespVO.class));
    //}
    //
    //@GetMapping("/page")
    //@Operation(summary = "获得采集记录分页")
    //@PreAuthorize("@ss.hasPermission('spider:task-log:query')")
    //public CommonResult<PageResult<TaskLogRespVO>> getTaskLogPage(@Valid TaskLogPageReqVO pageReqVO) {
    //    return success(taskLogService.getTaskLogPage(pageReqVO));
    //}

    //@GetMapping("/export-excel")
    //@Operation(summary = "导出采集记录 Excel")
    //@PreAuthorize("@ss.hasPermission('spider:task-log:export')")
    //@ApiAccessLog(operateType = EXPORT)
    //public void exportTaskLogExcel(@Valid TaskLogPageReqVO pageReqVO,
    //          HttpServletResponse response) throws IOException {
    //    pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
    //    List<TaskLogDO> list = taskLogService.getTaskLogPage(pageReqVO).getList();
    //    // 导出 Excel
    //    ExcelUtils.write(response, "采集记录.xls", "数据", TaskLogRespVO.class,
    //                    BeanUtils.toBean(list, TaskLogRespVO.class));
    //}

}