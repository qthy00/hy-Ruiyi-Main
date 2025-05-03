package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsAdvertisementMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.formula.functions.T;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/27 17:44
 **/
@Repository
@RequiredArgsConstructor
public class AdMonitoredDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final CmsAdvertisementMapper advertisementMapper;

    private final RedissonClient redissonClient;


    public Map<String, String> getName() {
        String json = stringRedisTemplate.opsForValue().get(CMS_AD_NAME_MONITOR);
        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<Map<String, String>>() {
            });
        }
        RLock lock = redissonClient.getLock("lock:" + CMS_AD_NAME_MONITOR);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁
            json = stringRedisTemplate.opsForValue().get(CMS_AD_NAME_MONITOR);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<Map<String, String>>() {});
            }
            Map<String, String> map = advertisementMapper.selectList(new LambdaQueryWrapperX<CmsAdvertisementDO>()
                    .select(CmsAdvertisementDO::getId, CmsAdvertisementDO::getName))
                    .stream()
                    .collect(Collectors.toMap(ad -> ad.getId().toString(), CmsAdvertisementDO::getName));

            setNameMap(map);
            return map;
        }finally {
            lock.unlock();
        }
    }

    public String getCacheValue(Long adId) {
        HashOperations<String, String, String> opsForHash = stringRedisTemplate.opsForHash();
        return opsForHash.get(CMS_AD_NAME_MONITOR, adId);
    }


    public String getUrl(Long siteId, Long adId) {
        String redisKey = formatKey(siteId, adId.toString());
        return stringRedisTemplate.opsForValue().get(redisKey);
    }


    public void setNameMap(Map<String, String> lists) {
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(CMS_AD_NAME_MONITOR, json);
    }


    public void setName(Long adId, String name) {
        stringRedisTemplate.opsForHash().put(CMS_AD_NAME_MONITOR, adId.toString(), name);
    }


    public void setUrl(Long siteId, Long adId, String redirectUrl) {
        String redisKey = formatKey(siteId, adId.toString());
        stringRedisTemplate.opsForValue().set(redisKey, redirectUrl);
    }

    public void deleteUrl(Long siteId, Long adId ) {
        String redisKey = formatKey(siteId, adId.toString());
        stringRedisTemplate.delete(redisKey);
    }

    public void deleteName() {
        stringRedisTemplate.delete(CMS_AD_NAME_MONITOR);
    }


    public Boolean hasKeyUrl() {
        return stringRedisTemplate.hasKey(CMS_AD_URL_MONITOR);
    }

    public Boolean hasKeyName() {
        return stringRedisTemplate.hasKey(CMS_AD_NAME_MONITOR);
    }

    public Boolean hasMapKey(Long adId) {
        return stringRedisTemplate.opsForHash().hasKey(CMS_AD_URL_MONITOR, adId);
    }


    private static String formatKey(Long siteId, String adId ) {
        return String.format(CMS_AD_URL_MONITOR, siteId, adId);
    }
}
