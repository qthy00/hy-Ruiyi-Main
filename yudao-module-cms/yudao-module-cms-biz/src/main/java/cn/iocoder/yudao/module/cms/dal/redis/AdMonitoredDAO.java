package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_AD_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/27 17:44
 **/
@Repository
@RequiredArgsConstructor
public class AdMonitoredDAO {

    private final StringRedisTemplate stringRedisTemplate;

    public Map<String, String> get() {
        String json = stringRedisTemplate.opsForValue().get(CMS_AD_MONITOR);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<Map<String, String>>(){});
    }

    public void set(Map<String, String> lists) {
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(CMS_AD_MONITOR, json);
    }


    public void delete() {
        stringRedisTemplate.delete(CMS_AD_MONITOR);
    }

    public Boolean hasKey() {
        return stringRedisTemplate.hasKey(CMS_AD_MONITOR);
    }

}
