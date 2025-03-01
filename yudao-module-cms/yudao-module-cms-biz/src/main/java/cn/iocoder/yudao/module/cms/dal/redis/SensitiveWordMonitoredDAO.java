package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.sensitive.SensitiveWordType;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Set;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_SENSITIVE_WORD_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/1 18:17
 **/
@Repository
public class SensitiveWordMonitoredDAO {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public Set<String> get(SensitiveWordType type) {
        String redisKey = formatKey(type);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<Set<String>>(){});
    }

    public void set(SensitiveWordType type, Set<String> lists) {
        String redisKey = formatKey(type);
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }


    public void delete(SensitiveWordType type) {
        String redisKey = formatKey(type);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(SensitiveWordType type) {
        String redisKey = formatKey(type);
        return stringRedisTemplate.hasKey(redisKey);
    }

    public String formatKey(SensitiveWordType type){
        return String.format(CMS_SENSITIVE_WORD_MONITOR, type.name());
    }
}
