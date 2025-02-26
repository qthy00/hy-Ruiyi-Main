package cn.iocoder.yudao.module.cms.job;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author Lilia
 * @Description 异步任务构造器
 * @date 2025/2/25 20:51
 **/
@Slf4j
public abstract class AsyncTask implements Runnable {

    /**
     * 任务ID
     */
    @Setter
    @Getter
    private String taskId;

    /**
     * 任务类型
     */
    @Setter
    @Getter
    private String type;

    /**
     * 任务状态
     */
    @Setter
    @Getter
    private TaskStatus status;

    /**
     * 任务准备执行时间，进入线程池队列的时间
     */
    @Getter
    private LocalDateTime readyTime;

    /**
     * 任务开始时间
     */
    @Getter
    private LocalDateTime startTime;

    /**
     * 任务结束时间
     */
    @Setter
    @Getter
    private LocalDateTime endTime;

    /**
     * 任务中断时间
     */
    @Setter
    @Getter
    private LocalDateTime interruptTime;

    /**
     * 任务进度百分比
     */
    @Setter
    @Getter
    private int percent;

    /**
     * 任务进度描述
     */
    @Setter
    @Getter
    private String progressMessage;

    /**
     * 任务错误信息记录
     */
    @Setter
    @Getter
    private List<String> errMessages;

    /**
     * 任务执行成功后的回调
     */
    @Setter
    @Getter
    private CompletableFuture<AsyncTask> callback;

    /**
     * 中断标识
     */
    private AtomicBoolean interrupt = new AtomicBoolean(false);

    /**
     * 是否可被中断
     */
    @Getter
    @Setter
    private boolean interruptible = false;

    public AsyncTask() {}

    public AsyncTask(String taskId) {
        this.taskId = taskId;
    }

    @Override
    public void run() {
        try {
            AsyncTaskManager.setCurrent(this);
            this.checkInterrupt();
            this.start();
            this.run0();
            this.completed();
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                this.setStatus(TaskStatus.INTERRUPTED);
            } else {
                this.setStatus(TaskStatus.FAILED);
                String err = e.getMessage();
                //if (e instanceof GlobalException ge && ge.getErrorCode() != null) {
                //    err = I18nUtils.get(ge.getErrorCode().value(), LocaleContextHolder.getLocale(), ge.getErrArgs());
                //}
                this.addErrorMessage(err);
            }
            this.setPercent(100);
            log.error("Async task run failed. ======={}", e.getMessage());
        } finally {
            this.setEndTime(LocalDateTime.now());
            AsyncTaskManager.removeCurrent();
        }
    }

    public abstract void run0() throws Exception;

    /**
     * 提交到线程池时执行
     */
    void ready() {
        log.debug("[{}]Task ready: {}", Thread.currentThread().getName(), this.getTaskId());
        this.status = TaskStatus.READY;
        this.readyTime = LocalDateTime.now();
    }

    /**
     * 任务开始执行
     */
    void start() {
        log.debug("[{}]Task start: {}", Thread.currentThread().getName(), this.getTaskId());
        this.status = TaskStatus.RUNNING;
        this.startTime = LocalDateTime.now();
    }

    /**
     * 任务完成
     */
    void completed() {
        this.setStatus(TaskStatus.SUCCESS);
        this.setPercent(100);
        if (this.getCallback() != null) {
            this.getCallback().complete(this);
        }
        log.debug("[{}]Task completed: {}", Thread.currentThread().getName(), this.getTaskId());
    }

    /**
     * 执行中断，设置中断标识
     */
    public void interrupt() {
        if (!this.interruptible || this.interrupt.get()) {
            return;
        }
        this.interrupt.set(true);
        this.setInterruptTime(LocalDateTime.now());
        log.debug("[{}]Task interrupted: {}", Thread.currentThread().getName(), this.getTaskId());
    }

    /**
     * 检查中断标识，抛出异常中断任务执行，需要run0中自行调用中断任务。
     *
     * @throws InterruptedException
     */
    public void checkInterrupt() throws InterruptedException {
        Assert.isFalse(this.interrupt.get(), () -> new InterruptedException("The task is interrupted: " + this.taskId));
    }

    public boolean isExpired(long expireSeconds) {
        return this.isEnd() && this.endTime.plusSeconds(expireSeconds).isBefore(LocalDateTime.now());
    }

    public long getCostTime() {
        if (this.endTime != null) {
            return Duration.between(this.startTime, this.endTime).getSeconds();
        }
        return Duration.between(this.startTime, LocalDateTime.now()).getSeconds();
    }

    public boolean isEnd() {
        return this.status == TaskStatus.SUCCESS || this.status == TaskStatus.FAILED
                || this.status == TaskStatus.INTERRUPTED;
    }

    public void setProgressInfo(int percent, String progressMessage) {
        this.percent = percent;
        this.progressMessage = progressMessage;
    }

    public void addErrorMessage(String message) {
        if (this.errMessages == null) {
            this.errMessages = new ArrayList<>();
        }
        if (this.errMessages.size() >= 100) {
            return; // 最多纪录100条错误信息
        }
        this.errMessages.add((this.errMessages.size() + 1) + "." + message);
    }

    public boolean isAlive() {
        return this.getStatus() == TaskStatus.READY || this.getStatus() == TaskStatus.RUNNING;
    }

}