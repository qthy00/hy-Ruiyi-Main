package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsAdvertisementMapper;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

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

    private final CmsAdvertisementMapper advertisementMapper;

    private final RedissonClient redissonClient;

    public Map<String, String> get() {
        String json = stringRedisTemplate.opsForValue().get(CMS_AD_MONITOR);
        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<Map<String, String>>() {
            });
        }
        RLock lock = redissonClient.getLock("lock:" + CMS_AD_MONITOR);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁
            json = stringRedisTemplate.opsForValue().get(CMS_AD_MONITOR);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<Map<String, String>>() {});
            }
            Map<String, String> map = advertisementMapper.selectList(new LambdaQueryWrapperX<CmsAdvertisementDO>()
                    .select(CmsAdvertisementDO::getId, CmsAdvertisementDO::getName))
                    .stream()
                    .collect(Collectors.toMap(ad -> ad.getId().toString(), CmsAdvertisementDO::getName));

            set(map);
            return map;
        }finally {
            lock.unlock();
        }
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
