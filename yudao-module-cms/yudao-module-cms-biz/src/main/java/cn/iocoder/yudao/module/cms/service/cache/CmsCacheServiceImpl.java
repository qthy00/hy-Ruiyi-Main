package cn.iocoder.yudao.module.cms.service.cache;

import cn.iocoder.yudao.framework.redis.config.YudaoRedisAutoConfiguration;
import jakarta.annotation.Resource;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author Lilia
 * @Description 自定义redis缓存接口的实现类
 * @date 2024-09-22 10:45
 **/
@Service
public class CmsCacheServiceImpl implements CmsCacheService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void set(String key, String value, long expiresInSeconds) {
        stringRedisTemplate.opsForValue().set(key, value, expiresInSeconds, TimeUnit.SECONDS);
    }

    @Override
    public void setList(String key, List<Object> values, long time) {
        redisTemplate.opsForList().leftPushAll(key, values);
        redisTemplate.expire(key, time, TimeUnit.SECONDS);
    }

    @Override
    public boolean exists(String key) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    @Override
    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }

    @Override
    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    @Override
    public List<String> getList(String var1) {
        return stringRedisTemplate.opsForList().range(var1, 0, -1);
    }

    @Override
    public Long increment(String key, long val) {
        return stringRedisTemplate.opsForValue().increment(key, val);
    }
}
