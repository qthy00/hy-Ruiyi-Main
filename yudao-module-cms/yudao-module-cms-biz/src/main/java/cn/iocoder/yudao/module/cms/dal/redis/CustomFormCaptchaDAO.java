package cn.iocoder.yudao.module.cms.dal.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_CUSTOM_FORM_CAPTCHA_MONITOR;

/**
 * @author Lilia
 * @Description CustomFormCaptcha缓存
 * @date 2025/2/19 23:59
 **/
@Repository
@RequiredArgsConstructor
public class CustomFormCaptchaDAO {

    private final StringRedisTemplate stringRedisTemplate;


    public String get(String uuid) {
        String redisKey = formatKey(uuid);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return stringRedisTemplate.opsForValue().get(redisKey);
    }


    public void set(String uuid, String value, int timeout, TimeUnit timeUnit ){
        String redisKey = formatKey(uuid);
        stringRedisTemplate.opsForValue().set(redisKey, value, timeout, timeUnit);
    }

    public void delete(String uuid){
        String redisKey = formatKey(uuid);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(String uuid){
        String redisKey = formatKey(uuid);
        return stringRedisTemplate.hasKey(redisKey);
    }

    public String formatKey(String uuid){
        return String.format(CMS_CUSTOM_FORM_CAPTCHA_MONITOR, uuid);
    }
}
