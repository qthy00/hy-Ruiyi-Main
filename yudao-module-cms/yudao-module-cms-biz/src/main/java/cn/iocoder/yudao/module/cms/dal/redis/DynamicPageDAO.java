package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.dynamicPage.CmsDynamicPageDO;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_DYNAMIC_PAGE_MONITOR;


/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 19:21
 **/
@Repository
public class DynamicPageDAO {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public CmsDynamicPageDO get(Long siteId) {
        String redisKey = formatKey(siteId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<CmsDynamicPageDO>(){});
    }

    public CmsDynamicPageDO getCacheByPath(Long siteId, String path) {
        String redisKey = cacheKeyByPath(siteId, path);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<CmsDynamicPageDO>(){});
    }

    public CmsDynamicPageDO getCacheByCode(Long siteId, String code) {
        String redisKey = cacheKeyByPath(siteId, code);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<CmsDynamicPageDO>(){});
    }



    public void set(CmsDynamicPageDO dynamicPage) {
        String redisKey = formatKey(dynamicPage.getSiteId());
        String json = JsonUtils.toJsonString(dynamicPage);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }

    public void setCache(CmsDynamicPageDO dynamicPage) {
        String redisKey1 = cacheKeyByPath(dynamicPage.getSiteId(), dynamicPage.getPath());
        String redisKey2 = cacheKeyByCode(dynamicPage.getSiteId(), dynamicPage.getPath());
        String json = JsonUtils.toJsonString(dynamicPage);
        stringRedisTemplate.opsForValue().set(redisKey1, json);
        stringRedisTemplate.opsForValue().set(redisKey2, json);
    }


    public void delete(Long siteId){
        String redisKey = formatKey(siteId);
        stringRedisTemplate.delete(redisKey);
    }

    public void clearCache(CmsDynamicPageDO dynamicPage){
        String redisKey1 = cacheKeyByPath(dynamicPage.getSiteId(), dynamicPage.getPath());
        String redisKey2 = cacheKeyByCode(dynamicPage.getSiteId(), dynamicPage.getPath());
        stringRedisTemplate.delete(redisKey1);
        stringRedisTemplate.delete(redisKey2);
    }

    public Boolean hasKey(Long siteId){
        String redisKey = formatKey(siteId);
        return stringRedisTemplate.hasKey(redisKey);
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
