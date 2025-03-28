package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsSensitiveWordDO;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsSensitiveWordMapper;
import cn.iocoder.yudao.module.cms.sensitive.SensitiveWordType;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_SENSITIVE_WORD_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/1 18:17
 **/
@Repository
@RequiredArgsConstructor
public class SensitiveWordMonitoredDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final CmsSensitiveWordMapper wordMapper;

    private final RedissonClient redissonClient;

    public Set<String> get(SensitiveWordType type) {
        String redisKey = formatKey(type);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            return JsonUtils.parseObject(json, new TypeReference<Set<String>>() {});
        }
        RLock lock = redissonClient.getLock("lock:" + redisKey);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁

            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<Set<String>>() {
                });
            }
            List<CmsSensitiveWordDO> list = wordMapper.selectList(new LambdaQueryWrapperX<CmsSensitiveWordDO>()
                    .eq(CmsSensitiveWordDO::getType, type.name())
            );
            Set<String> words = list.stream().map(CmsSensitiveWordDO::getWord).collect(Collectors.toSet());

            set(type, words);
            return words;
        }finally {
            lock.unlock();
        }
    }

    public void set(SensitiveWordType type, Set<String> lists) {
        String redisKey = formatKey(type);
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }


    public void delete(SensitiveWordType type) {
        String redisKey = formatKey(type);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(SensitiveWordType type) {
        String redisKey = formatKey(type);
        return stringRedisTemplate.hasKey(redisKey);
    }

    public String formatKey(SensitiveWordType type){
        return String.format(CMS_SENSITIVE_WORD_MONITOR, type.name());
    }
}
