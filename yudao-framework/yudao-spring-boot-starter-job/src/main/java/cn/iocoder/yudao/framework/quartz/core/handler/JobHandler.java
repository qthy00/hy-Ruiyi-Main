package cn.iocoder.yudao.framework.quartz.core.handler;

/**
 * 任务处理器
 *
 * @author 芋道源码
 */
public interface JobHandler {

    String BEAN_PREFIX = "ScheduledHandler_";

    /**
     * 执行任务
     *
     * @param param 参数
     * @return 结果
     * @throws Exception 异常
     */
    String execute(String param) throws Exception;

}
