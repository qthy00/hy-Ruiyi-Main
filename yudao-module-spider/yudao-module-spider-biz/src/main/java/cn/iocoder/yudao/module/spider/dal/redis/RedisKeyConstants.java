package cn.iocoder.yudao.module.spider.dal.redis;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 13:25
 **/
public interface RedisKeyConstants {
    /**
     * 采集任务需要处理的url地址信息缓存
     * KEY 格式：spider:collection:taskUrls:{taskId}
     * VALUE 数据格式
     */
    String COLLECTION_TASK_URLS = "spider:collection:taskUrls:%s";

    /**
     * 采集任务已处理的url地址信息缓存
     * KEY 格式：spider:collection:existUrls:{taskId}
     * VALUE 数据格式
     */
    String COLLECTION_EXIST_URLS = "spider:collection:existUrls:%s";

    /**
     * 采集任务需要处理的文件地址信息缓存
     * KEY 格式：spider:collection:fileUrls:{fileName}
     * VALUE 数据格式
     */
    String COLLECTION_FILE_URLS = "spider:collection:fileUrls:%s";
}
