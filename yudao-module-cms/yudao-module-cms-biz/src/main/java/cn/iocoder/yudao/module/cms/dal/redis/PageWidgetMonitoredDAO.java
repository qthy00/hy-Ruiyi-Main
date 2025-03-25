package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsPageWidgetMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_SENSITIVE_WORD_MONITOR;
import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.PAGE_WIDGET_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 00:18
 **/
@Repository
@RequiredArgsConstructor
public class PageWidgetMonitoredDAO {
    private final StringRedisTemplate stringRedisTemplate;

    private final CmsPageWidgetMapper pageWidgetMapper;

    private final RedissonClient redissonClient;

    private static String formatKey(Long siteId, String code) {
        return String.format(PAGE_WIDGET_MONITOR, siteId, code);
    }

    public CmsPageWidgetDO get(Long siteId, String code) {
        String redisKey = formatKey(siteId, code);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<CmsPageWidgetDO>() {
            });
        }
        RLock lock = redissonClient.getLock("lock:" + redisKey);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁

            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<CmsPageWidgetDO>() {
                });
            }
            CmsPageWidgetDO pageWidgetDO = pageWidgetMapper.selectOne(new LambdaQueryWrapperX<CmsPageWidgetDO>()
                    .eq(CmsPageWidgetDO::getSiteId, siteId)
                    .eq(CmsPageWidgetDO::getCode, code)
            );
            if (pageWidgetDO != null) {
               set(siteId, code, pageWidgetDO);
            }
            return pageWidgetDO;
        }finally {
            lock.unlock();
        }
    }

    public void set(Long siteId, String code, CmsPageWidgetDO value) {
        String redisKey = formatKey(siteId, code);
        String json = JsonUtils.toJsonString(value);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }


    public void delete(Long siteId, String code) {
        String redisKey = formatKey(siteId, code);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(Long siteId, String code) {
        String redisKey = formatKey(siteId, code);
        return stringRedisTemplate.hasKey(redisKey);
    }






}
