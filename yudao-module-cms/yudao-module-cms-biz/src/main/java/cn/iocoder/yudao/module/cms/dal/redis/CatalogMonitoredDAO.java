package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.mysql.column.CmsColumnMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.*;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.COLUMN_MANAGER_NOT_EXISTS;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 21:25
 **/
@Repository
@RequiredArgsConstructor
public class CatalogMonitoredDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final CmsColumnMapper cmsColumnMapper;

    private final RedissonClient redissonClient;

    public CmsColumnDO get(Long cateId){
        String redisKey = formatKey("id", cateId, null);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<CmsColumnDO>(){});
        }
        RLock lock = redissonClient.getLock("lock:" + redisKey);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁

            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<CmsColumnDO>(){});
            }
            // 5. 缓存未命中，查询数据库
            CmsColumnDO column = cmsColumnMapper.selectById(cateId);
            if (column == null) {
                throw exception(COLUMN_MANAGER_NOT_EXISTS);
            }
            // 6. 序列化并写入缓存
            set(column);
            return column;
        } finally {
            lock.unlock();
        }
    }

    public CmsColumnDO getByAlias(Long siteId, String alias){
        String redisKey = formatKey("alias", siteId, alias);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<CmsColumnDO>(){});
        }
        // 3. 使用细粒度锁（基于cateId）
        synchronized (alias.intern()) {
            // 4. 第二次检查缓存，避免其他线程已写入
            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<CmsColumnDO>(){});
            }
            // 5. 缓存未命中，查询数据库
            CmsColumnDO column = cmsColumnMapper.selectOne(
                    CmsColumnDO::getAlias, alias,
                    CmsColumnDO::getSiteId, siteId);
            if (column == null) {
                throw exception(COLUMN_MANAGER_NOT_EXISTS);
            }
            // 6. 序列化并写入缓存
            setByAlias(column);
            return column;
        }
    }

    public void set(CmsColumnDO cmsColumnDO) {
        String redisKey = formatKey("id", cmsColumnDO.getId(), null);
        String json = JsonUtils.toJsonString(cmsColumnDO);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }

    public void setByAlias(CmsColumnDO cmsColumnDO) {
        String redisKey = formatKey("alias", cmsColumnDO.getSiteId(), cmsColumnDO.getAlias());
        String json = JsonUtils.toJsonString(cmsColumnDO);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }


    public void delete(CmsColumnDO cmsColumnDO) {
        String redisKey1 = formatKey("id", cmsColumnDO.getId(), null);
        String redisKey2 = formatKey("alias",cmsColumnDO.getSiteId(), cmsColumnDO.getAlias());
        stringRedisTemplate.delete(redisKey1);
        stringRedisTemplate.delete(redisKey2);
    }


    public Boolean hasKey(Long cateId) {
        String redisKey = formatKey("id", cateId, null);
        return stringRedisTemplate.hasKey(redisKey);
    }

    public Boolean hasAliasKey(Long siteId, String alias) {
        String redisKey = formatKey("alias", siteId, alias);
        return stringRedisTemplate.hasKey(redisKey);
    }



    private static String formatKey(String type, Long id, String alias ) {
        if(type.equals("alias")){
            return String.format(CMS_CATALOG_ALIAS, id, alias);
        }
        return String.format(CMS_CATALOG_ID, id);
    }

}
