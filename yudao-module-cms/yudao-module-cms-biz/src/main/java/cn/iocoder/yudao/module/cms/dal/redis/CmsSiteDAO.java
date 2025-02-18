package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_SITE;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 11:13
 **/
@Repository
public class CmsSiteDAO {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public CmsSiteDO get(Long siteId) {
        String redisKey = formatKey(siteId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<CmsSiteDO>(){});
    }

    public void set(Long siteId, Map<String, Map<String, String>> lists) {
        String redisKey = formatKey(siteId);
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }


    public void delete(Long siteId) {
        String redisKey = formatKey(siteId);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(Long siteId) {
        return stringRedisTemplate.hasKey(formatKey(siteId));
    }

    private static String formatKey(Long siteId) {
        return String.format(CMS_SITE, siteId);
    }

}
