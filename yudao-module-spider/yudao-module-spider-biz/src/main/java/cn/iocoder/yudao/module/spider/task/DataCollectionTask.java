package cn.iocoder.yudao.module.spider.task;

import lombok.Getter;
import lombok.Setter;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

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

    // 使用 ReentrantLock 控制任务状态
    private final Lock lock = new ReentrantLock();

    // 启动任务
    public void start() {
        lock.lock();
        try {
            this.running = true;
            this.paused = false;
            progress = 0;
        } finally {
            lock.unlock();
        }
    }

    // 暂停任务
    public void pause() {
        lock.lock();
        try {
            if (running) {
                this.paused = true;
            }
        } finally {
            lock.unlock();
        }
    }

    // 恢复任务
    public void resume() {
        lock.lock();
        try {
            if (running && paused) {
                this.paused = false;
            }
        } finally {
            lock.unlock();
        }
    }

    // 停止任务
    public void stop() {
        lock.lock();
        try {
            this.running = false;
            this.paused = false;
        } finally {
            lock.unlock();
        }
    }

    // 判断是否正在运行且未暂停
    public boolean isActive() {
        return running && !paused;
    }



    //public void start() {
    //    this.running = true;
    //    this.paused = false;
    //}
    //
    //public void pause() { this.paused = true; }
    //
    //public void resume() {
    //    this.running = true;
    //    this.paused = false;
    //}
    //
    //public void stop() {
    //    this.running = false;
    //    this.paused = false;
    //}

}
