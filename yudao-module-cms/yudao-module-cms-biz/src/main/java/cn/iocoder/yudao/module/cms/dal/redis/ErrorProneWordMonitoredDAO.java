package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;
import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_ERR_PRONE_WORD_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/1 18:52
 **/
@Repository
public class ErrorProneWordMonitoredDAO {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public Map<String, String> get() {
        String json = stringRedisTemplate.opsForValue().get(CMS_ERR_PRONE_WORD_MONITOR);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<Map<String, String>>(){});
    }

    public void set(Map<String, String> lists) {
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(CMS_ERR_PRONE_WORD_MONITOR, json);
    }


    public void delete() {
        stringRedisTemplate.delete(CMS_ERR_PRONE_WORD_MONITOR);
    }

    public Boolean hasKey() {
        return stringRedisTemplate.hasKey(CMS_ERR_PRONE_WORD_MONITOR);
    }
}
