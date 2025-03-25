package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.site.CmsSiteMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_SITE;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 11:13
 **/
@Repository
@RequiredArgsConstructor
public class CmsSiteDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final CmsSiteMapper siteMapper;

    private final RedissonClient redissonClient;

    public CmsSiteDO get(Long siteId) {
        String redisKey = formatKey(siteId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            // 使用 Jackson 的 TypeReference 指定具体的泛型类型
            return JsonUtils.parseObject(json, new TypeReference<CmsSiteDO>() {});
        }

        RLock lock = redissonClient.getLock("lock:" + redisKey);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁
            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                // 使用 Jackson 的 TypeReference 指定具体的泛型类型
                return JsonUtils.parseObject(json, new TypeReference<CmsSiteDO>() {});
            }

            CmsSiteDO site = siteMapper.selectById(siteId);
            if (site != null) {
                set(site);
            }
            return site;
        }finally {
            lock.unlock();
        }
    }

    public void set(CmsSiteDO site) {
        String redisKey = formatKey(site.getId());
        String json = JsonUtils.toJsonString(site);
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
