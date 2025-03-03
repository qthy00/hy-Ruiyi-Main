package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.dal.dto.MetaModel;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_MODEL_MONITOR;
import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_TEMPLATE_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/23 16:21
 **/
@Repository
public class ModelDAO {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public MetaModel get(Long modelId) {
        String redisKey = formatKey(modelId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if(json == null){
            return null;
        }
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<MetaModel>(){});
    }


    public void set(Long modelId, MetaModel value ){
        String redisKey = formatKey(modelId);
        String json = JsonUtils.toJsonString(value);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }

    public void delete(Long modelId){
        String redisKey = formatKey(modelId);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(Long modelId){
        String redisKey = formatKey(modelId);
        return stringRedisTemplate.hasKey(redisKey);
    }
    
    
    public String formatKey(Long modelId){
        return String.format(CMS_MODEL_MONITOR, modelId);
    }
}
