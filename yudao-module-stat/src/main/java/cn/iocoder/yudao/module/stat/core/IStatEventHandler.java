package cn.iocoder.yudao.module.stat.core;

/**
 * @author Lilia
 * @Description 统计事件类型
 * @date 2025/3/21 14:25
 **/
public interface IStatEventHandler {

    static final String BEAN_PREFIX = "StatEventHandler_";

    /**
     * 事件类型，唯一标识
     */
    String getType();

    /**
     * 处理事件
     */
    void handle(StatEvent event);
}
