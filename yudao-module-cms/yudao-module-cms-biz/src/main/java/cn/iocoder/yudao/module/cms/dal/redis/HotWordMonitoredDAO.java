package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsHotWordGroupMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsHotWordMapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.*;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 07:03
 **/
@Repository
@RequiredArgsConstructor
public class HotWordMonitoredDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final CmsHotWordGroupMapper hotWordGroupMapper;
    private final CmsHotWordMapper hotWordMapper;

    private final RedissonClient redissonClient;

    public Map<String, HotWordCache> get(String code, String owner) {
        String redisKey = formatKey(code);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<Map<String, HotWordCache>>() {
            });
        }
        RLock lock = redissonClient.getLock("lock:" + redisKey);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁
            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<Map<String, HotWordCache>>() {
                });
            }
            Optional<CmsHotWordGroupDO> groupOpt = new LambdaQueryChainWrapper<>(this.hotWordGroupMapper)
                    .eq(CmsHotWordGroupDO::getOwner, owner)
                    .eq(CmsHotWordGroupDO::getCode, code).oneOpt();

            Map<String, HotWordCache> map = groupOpt.map(hotWordGroup -> new LambdaQueryChainWrapper<>(this.hotWordMapper)
                    .eq(CmsHotWordDO::getGroupId, hotWordGroup.getId())
                    .list().stream()
                    .collect(Collectors.toMap(CmsHotWordDO::getWord, w ->
                            new HotWordCache(w.getWord(), w.getUrl(), w.getUrlTarget())
                    ))
            ).orElseGet(Map::of);
            set(code, map);
            return map;
        }finally {
            lock.unlock();
        }
    }

    public void set(String type, Map<String, HotWordCache> map) {
        String redisKey = formatKey(type);
        String json = JsonUtils.toJsonString(map);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }


    public void delete(String type) {
        String redisKey = formatKey(type);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(String type) {
        String redisKey = formatKey(type);
        return stringRedisTemplate.hasKey(redisKey);
    }

    private static String formatKey(String type) {
        return String.format(CMS_SENSITIVE_WORD_MONITOR, type);
    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HotWordCache {
        private String word;
        private String url;
        private String target;
    }
}
