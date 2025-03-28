package cn.iocoder.yudao.module.system.controller.admin.async.vo;

import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/7 01:37
 **/
@Schema(description = "管理后台 - 异步任务 Response VO")
@Data
public class AsyncTaskVO {

    /**
     * 任务ID
     */
    @Schema(description = "任务ID")
    private String taskId;

    /**
     * 任务类型
     */
    @Schema(description = "任务类型")
    private String type;

    /**
     * 任务状态
     */
    @Schema(description = "任务状态")
    private TaskStatus status;

    /**
     * 任务准备执行时间，进入线程池队列的时间
     */
    @Schema(description = "任务准备执行时间，进入线程池队列的时间")
    private LocalDateTime readyTime;

    /**
     * 任务开始时间
     */
    @Schema(description = "任务开始时间")
    private LocalDateTime startTime;

    /**
     * 任务结束时间
     */
    @Schema(description = "任务结束时间")
    private LocalDateTime endTime;

    /**
     * 任务进度百分比
     */
    @Schema(description = "任务进度百分比")
    private int percent;

    /**
     * 任务进度描述
     */
    @Schema(description = "任务进度描述")
    private String progressMessage;

    /**
     * 任务错误信息记录
     */
    @Schema(description = "任务错误信息记录")
    private List<String> errMessages;

    public AsyncTaskVO(AsyncTask task) {
        this.taskId = task.getTaskId();
        this.type = task.getType();
        this.status = task.getStatus();
        this.readyTime = task.getReadyTime();
        this.startTime = task.getStartTime();
        this.endTime = task.getEndTime();
        this.percent = task.getPercent();
        this.progressMessage = task.getProgressMessage();
        this.errMessages = task.getErrMessages();
    }
}
