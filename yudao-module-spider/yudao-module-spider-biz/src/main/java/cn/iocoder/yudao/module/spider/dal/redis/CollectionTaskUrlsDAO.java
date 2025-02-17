package cn.iocoder.yudao.module.spider.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;

import static cn.iocoder.yudao.module.spider.dal.redis.RedisKeyConstants.COLLECTION_TASK_URLS;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 13:20
 **/
@Repository
public class CollectionTaskUrlsDAO {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public Map<String, Map<String, String>> get(Integer taskId) {
        String redisKey = formatKey(taskId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<Map<String, Map<String, String>>>(){});
    }

    public void set(Integer taskId, Map<String, Map<String, String>> lists) {
        String redisKey = formatKey(taskId);
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }


    public void delete(Integer taskId) {
        String redisKey = formatKey(taskId);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(Integer taskId) {
        return stringRedisTemplate.hasKey(formatKey(taskId));
    }

    private static String formatKey(Integer taskId) {
        return String.format(COLLECTION_TASK_URLS, taskId);
    }

}
