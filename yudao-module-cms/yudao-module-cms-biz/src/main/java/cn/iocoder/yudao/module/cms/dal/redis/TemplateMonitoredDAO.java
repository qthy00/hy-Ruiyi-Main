package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.dal.mysql.template.CmsTemplateMapper;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_TEMPLATE_MONITOR;

/**
 * @author Lilia
 * @Description 模板include缓存
 * @date 2025/2/19 23:59
 **/
@Repository
@RequiredArgsConstructor
public class TemplateMonitoredDAO {

    private final StringRedisTemplate stringRedisTemplate;


    public String get(String key) {
        String redisKey = formatKey(key);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            // 使用 Jackson 的 TypeReference 指定具体的泛型类型
            return JsonUtils.parseObject(json, new TypeReference<String>(){});
        }
        return null;
    }


    public void set(String key, String value, int timeout, TimeUnit timeUnit ){
        String redisKey = formatKey(key);
        stringRedisTemplate.opsForValue().set(redisKey, value, timeout, timeUnit);
    }

    public void delete(String key){
        String redisKey = formatKey(key);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(String key){
        String redisKey = formatKey(key);
        return stringRedisTemplate.hasKey(redisKey);
    }

    public String formatKey(String key){
        return String.format(CMS_TEMPLATE_MONITOR, key);
    }
}
