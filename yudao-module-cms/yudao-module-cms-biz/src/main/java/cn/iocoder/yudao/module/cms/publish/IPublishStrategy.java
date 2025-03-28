package cn.iocoder.yudao.module.cms.publish;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 21:53
 **/
public interface IPublishStrategy {
    /**
     * 发布策略ID
     */
    String getId();

    /**
     * 创建发布任务
     *
     * @param dataType 数据类型
     * @param dataId 数据ID
     */
    void publish(String dataType, String dataId);

    /**
     * 获取待处理发布任务数量
     */
    long getTaskCount();

    /**
     * 清空所有待处理发布任务
     */
    void cleanTasks();
}
