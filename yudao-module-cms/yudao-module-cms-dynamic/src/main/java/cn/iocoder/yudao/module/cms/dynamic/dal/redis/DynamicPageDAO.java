package cn.iocoder.yudao.module.cms.dynamic.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dynamic.dal.dataobject.CmsDynamicPageDO;
import cn.iocoder.yudao.module.cms.dynamic.dal.mysql.CmsDynamicPageMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_DYNAMIC_PAGE_MONITOR;


/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 19:21
 **/
@Repository
@RequiredArgsConstructor
public class DynamicPageDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final CmsDynamicPageMapper dynamicPageMapper;

    private final RedissonClient redissonClient;

    private CmsDynamicPageDO getCache(Long siteId, String key, Consumer<LambdaQueryWrapperX<CmsDynamicPageDO>> condition) {
        String redisKey = cacheKeyByPath(siteId, key);
        String json = stringRedisTemplate.opsForValue().get(redisKey);

        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<CmsDynamicPageDO>() {});
        }

        RLock lock = redissonClient.getLock("lock:" + redisKey);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁

            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<CmsDynamicPageDO>() {});
            }

            LambdaQueryWrapperX<CmsDynamicPageDO> queryWrapper = new LambdaQueryWrapperX<>();
            queryWrapper.eq(CmsDynamicPageDO::getSiteId, siteId);
            condition.accept(queryWrapper);

            CmsDynamicPageDO dynamicPageDO = dynamicPageMapper.selectOne(queryWrapper);
            if (dynamicPageDO != null) {
                stringRedisTemplate.opsForValue().set(redisKey, JsonUtils.toJsonString(dynamicPageDO));
            }
            return dynamicPageDO;
        } finally {
            lock.unlock();
        }
    }

    public CmsDynamicPageDO getCacheByPath(Long siteId, String path) {
        return getCache(siteId, path, wrapper ->
                wrapper.eq(CmsDynamicPageDO::getPath, path));
    }

    public CmsDynamicPageDO getCacheByCode(Long siteId, String code) {
        return getCache(siteId, code, wrapper ->
                wrapper.eq(CmsDynamicPageDO::getCode, code));
    }


    public void setCache(CmsDynamicPageDO dynamicPage) {
        String redisKey1 = cacheKeyByPath(dynamicPage.getSiteId(), dynamicPage.getPath());
        String redisKey2 = cacheKeyByCode(dynamicPage.getSiteId(), dynamicPage.getPath());
        String json = JsonUtils.toJsonString(dynamicPage);
        stringRedisTemplate.opsForValue().set(redisKey1, json);
        stringRedisTemplate.opsForValue().set(redisKey2, json);
    }


    public void clearCache(CmsDynamicPageDO dynamicPage){
        String redisKey1 = cacheKeyByPath(dynamicPage.getSiteId(), dynamicPage.getPath());
        String redisKey2 = cacheKeyByCode(dynamicPage.getSiteId(), dynamicPage.getPath());
        stringRedisTemplate.delete(redisKey1);
        stringRedisTemplate.delete(redisKey2);
    }


    public String formatKey(Long siteId){
        return String.format(CMS_DYNAMIC_PAGE_MONITOR, siteId);
    }

    private String cacheKeyByPath(Long siteId, String path) {
        return formatKey(siteId) + ":path:" + path;
    }

    private String cacheKeyByCode(Long siteId, String code) {
        return formatKey(siteId) + ":code:" + code;
    }

}
