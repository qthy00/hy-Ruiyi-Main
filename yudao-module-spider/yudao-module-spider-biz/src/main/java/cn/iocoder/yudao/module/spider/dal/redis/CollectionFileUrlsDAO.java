package cn.iocoder.yudao.module.spider.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.spider.dal.redis.RedisKeyConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 13:42
 **/
@Repository
public class CollectionFileUrlsDAO {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public List<String> get(String fileName) {
        String redisKey = formatKey(fileName);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<List<String>>(){});
    }

    public void set(String fileName, List<String> lists) {
        String redisKey = formatKey(fileName);
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(redisKey, json);
        stringRedisTemplate.expire(redisKey, 1, TimeUnit.DAYS);
    }


    public void delete(String fileName) {
        String redisKey = formatKey(fileName);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(String fileName) {
        return stringRedisTemplate.hasKey(formatKey(fileName));
    }

    private static String formatKey(String fileName) {
        return String.format(COLLECTION_FILE_URLS, fileName);
    }

}
