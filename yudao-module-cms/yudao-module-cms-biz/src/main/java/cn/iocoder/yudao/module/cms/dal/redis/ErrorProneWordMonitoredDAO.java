package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsErrorProneWordDO;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsErrorProneWordMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_ERR_PRONE_WORD_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/1 18:52
 **/
@Repository
@RequiredArgsConstructor
public class ErrorProneWordMonitoredDAO {

    private final StringRedisTemplate stringRedisTemplate;
    private final CmsErrorProneWordMapper cmsErrorProneWordMapper;
    private final RedissonClient redissonClient;

    public Map<String, String> get() {
        String json = stringRedisTemplate.opsForValue().get(CMS_ERR_PRONE_WORD_MONITOR);
        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<Map<String, String>>() {
            });
        }
        RLock lock = redissonClient.getLock("lock:" + CMS_ERR_PRONE_WORD_MONITOR);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁
            json = stringRedisTemplate.opsForValue().get(CMS_ERR_PRONE_WORD_MONITOR);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<Map<String, String>>() {
                });
            }
            List<CmsErrorProneWordDO> list = cmsErrorProneWordMapper.selectList(new LambdaQueryWrapperX<CmsErrorProneWordDO>()
                    .select(List.of(CmsErrorProneWordDO::getWord, CmsErrorProneWordDO::getReplaceWord)));
            Map<String, String> map = list.stream().collect(Collectors.toMap(CmsErrorProneWordDO::getWord, CmsErrorProneWordDO::getReplaceWord));
            set(map);
            return map;
        }finally {
            lock.unlock();
        }
    }

    public void set(Map<String, String> lists) {
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(CMS_ERR_PRONE_WORD_MONITOR, json);
    }


    public void delete() {
        stringRedisTemplate.delete(CMS_ERR_PRONE_WORD_MONITOR);
    }

    public Boolean hasKey() {
        return stringRedisTemplate.hasKey(CMS_ERR_PRONE_WORD_MONITOR);
    }
}
