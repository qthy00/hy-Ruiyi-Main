package cn.iocoder.yudao.module.spider.task;

import lombok.Getter;
import lombok.Setter;

/**
 * @author Lilia
 * @Description 管理采集任务的状态
 * @date 2024-11-01 23:13
 **/
@Getter
public class DataCollectionTask {
    private volatile boolean paused = false;
    private volatile boolean running = false;

    @Setter
    private int progress = 0;

    public void start() {
        this.running = true;
        this.paused = false;
    }

    public void pause() { this.paused = true; }

    public void resume() {
        this.running = true;
        this.paused = false;
    }

    public void stop() {
        this.running = false;
        this.paused = false;
    }

}
