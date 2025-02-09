package cn.iocoder.yudao.module.search.dal.redis.dto;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.search.vo.CmsQuestionDoc;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.search.dal.redis.RedisKeyConstants.DUPLICATE_QUESTION;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/7 12:27
 **/
@Repository
public class CmsQuestionRedisDAO {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public List<List<CmsQuestionDoc>> get(Long userId) {
        String redisKey = formatKey(userId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<List<List<CmsQuestionDoc>>>(){});
    }

    public void set(Long userId, List<List<CmsQuestionDoc>> lists) {
        String redisKey = formatKey(userId);
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(redisKey, json, 5000, TimeUnit.SECONDS);
    }

    public PageResult<List<CmsQuestionDoc>> getGroupPage(Long userId, long page, long pageSize) {
        String redisKey = formatKey(userId);
        ListOperations<String, String> listOps = stringRedisTemplate.opsForList();

        // 获取 Redis List 的总记录数（即外层 List 的长度）
        Long total = listOps.size(redisKey);
        if (total == null || total <= 0) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }

        // 计算 Redis List 的起始和结束索引（Redis List 下标从 0 开始）
        long start = (page - 1) * pageSize;
        long end = start + pageSize - 1;

        // 获取指定范围内的 JSON 字符串
        List<String> groupJsons = listOps.range(redisKey, start, end);
        // 反序列化每个 JSON 字符串为 List<CmsQuestionDoc>
        List<List<CmsQuestionDoc>> groups = new ArrayList<>();
        if (groupJsons != null && !groupJsons.isEmpty()) {
            for (String json : groupJsons) {
                // 反序列化每个 JSON 字符串为 List<CmsQuestionDoc>
                List<CmsQuestionDoc> group = JsonUtils.parseObject(json, new TypeReference<List<CmsQuestionDoc>>() {
                });
                groups.add(group);
            }
        }
        return new PageResult<>(groups,total);
    }

    public void setGroups(Long userId, List<List<CmsQuestionDoc>> groups) {
        String redisKey = formatKey(userId);
        // 清除之前的数据，避免数据叠加
        stringRedisTemplate.delete(redisKey);

        // 获取 Redis List 操作对象
        ListOperations<String, String> listOps = stringRedisTemplate.opsForList();

        // 遍历外层 List，每个内层 List 单独存为一个元素
        for (List<CmsQuestionDoc> group : groups) {
            // 转换为 JSON 字符串
            String json = JsonUtils.toJsonString(group);
            listOps.rightPush(redisKey, json);
        }

        // 设置缓存过期时间（例如 5000 秒）
        stringRedisTemplate.expire(redisKey, 5000, TimeUnit.SECONDS);
    }


    public void delete(Long userId) {
        String redisKey = formatKey(userId);
        stringRedisTemplate.delete(redisKey);
    }

    public void deleteList(Collection<Long> userIds) {
        List<String> redisKeys = CollectionUtils.convertList(userIds, CmsQuestionRedisDAO::formatKey);
        stringRedisTemplate.delete(redisKeys);
    }

    public Boolean hasKey(Long userId) {
        return stringRedisTemplate.hasKey(formatKey(userId));
    }

    private static String formatKey(Long userId) {
        return String.format(DUPLICATE_QUESTION, userId);
    }

}
