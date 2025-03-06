package cn.iocoder.yudao.module.system.controller.admin.async;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.controller.admin.async.vo.AsyncTaskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotEmpty;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ASYNC_TASK_NOT_FOUND;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/7 01:25
 **/
@Tag(name = "管理后台 - 异步任务")
@RestController
@RequestMapping("/system/async")
@Validated
public class AsyncController {

    @Resource
    private AsyncTaskManager asyncTaskManager;

    @GetMapping("/task")
    @Operation(summary = "获取异步任务列表")
    @Parameters({
            @Parameter(name = "type", required = false, description = "类型"),
            @Parameter(name = "id", required = false,  description = "任务编号")
    })
    public CommonResult<List<AsyncTaskVO>> getAsyncTaskList(@RequestParam(value = "type", required = false) String type,
                                                            @RequestParam(value = "id", required = false) String taskId) {
        List<AsyncTask> taskList = this.asyncTaskManager.getTaskList();
        List<AsyncTaskVO> list = taskList.stream()
                .filter(t -> (StringUtils.isBlank(type) || t.getType().contains(type))
                        && (StringUtils.isBlank(taskId) || t.getTaskId().contains(taskId)))
                .map(AsyncTaskVO::new)
                .sorted(Comparator.comparing(AsyncTaskVO::getReadyTime).reversed())
                .toList();
        return success(list);
    }


    @GetMapping("/task/{taskId}")
    @Operation(summary = "异步任务详情")
    public CommonResult<AsyncTaskVO> getAsyncTaskInfo(@PathVariable("taskId") String taskId) {
        AsyncTask task = this.asyncTaskManager.getTask(taskId);
        if(task == null){
            throw exception(ASYNC_TASK_NOT_FOUND,taskId);
        }
        return success(new AsyncTaskVO(task));
    }


    @PutMapping("/task/stop")
    @Operation(summary = "停止异步任务")
    public CommonResult<Boolean> stopAsyncTask(@RequestBody @NotEmpty List<String> taskIds) {
        for (String taskId : taskIds) {
            AsyncTask task = this.asyncTaskManager.getTask(taskId);
            if (!task.isInterruptible()) {
                return error(1_002_029_101,"The task cannot be interrupted: " + taskId);
            }
            this.asyncTaskManager.cancel(taskId);
        }
        return success(true);
    }

    @DeleteMapping("/task/remove")
    @Operation(summary = "删除异步任务")
    public CommonResult<Boolean> deleteAsyncTask(@RequestBody @NotEmpty List<String> taskIds) {
        for (String taskId : taskIds) {
            this.asyncTaskManager.removeById(taskId);
        }
        return success(true);
    }


}
