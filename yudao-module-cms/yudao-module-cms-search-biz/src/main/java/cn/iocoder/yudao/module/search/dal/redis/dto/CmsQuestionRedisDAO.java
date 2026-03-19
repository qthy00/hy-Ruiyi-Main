package cn.iocoder.yudao.module.search.dal.redis.dto;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.search.vo.ESQuestionVO;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;
import org.springframework.util.DigestUtils;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.search.dal.redis.RedisKeyConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/7 12:27
 **/
@Slf4j
@Repository
public class CmsQuestionRedisDAO {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private static final Duration EXPIRE_TIME = Duration.ofMinutes(30);

    public void setFingerprints(Long userId, Set<String> newFingerprints) {
        String redisKey = formatFingerprintsKey(userId);
        stringRedisTemplate.opsForSet().add(redisKey, newFingerprints.toArray(new String[0]));
        stringRedisTemplate.expire(redisKey, EXPIRE_TIME);
    }


    public List<Boolean> existsFlags (Long userId, List<String> fingerprints){
        String redisKey = formatFingerprintsKey(userId);
        return fingerprints.stream()
                .map(fp -> stringRedisTemplate.opsForSet().isMember(redisKey, fp))
                .collect(Collectors.toList());
    }

    public void setGroups(Long userId, List<List<ESQuestionVO>> groups) {
        String redisKey = formatKey(userId);
        // 清除之前的数据，避免数据叠加
        stringRedisTemplate.delete(redisKey);

        // 获取 Redis List 操作对象
        ListOperations<String, String> listOps = stringRedisTemplate.opsForList();

        // 遍历外层 List，每个内层 List 单独存为一个元素
        for (List<ESQuestionVO> group : groups) {
            // 转换为 JSON 字符串
            String json = JsonUtils.toJsonString(group);
            listOps.rightPush(redisKey, json);
        }

        // 设置缓存过期时间（例如 5000 秒）
        stringRedisTemplate.expire(redisKey, EXPIRE_TIME);
    }




    /**
     * 保存聚类结果
     */
    public void saveResult(List<ESQuestionVO> group, Long userId) {
        List<List<ESQuestionVO>> lists = processData(group);
        if (CollUtil.isEmpty(lists)) return;

        for (List<ESQuestionVO> g : lists){
            saveResult1(userId, g);
        }
    }

    private List<List<ESQuestionVO>> processData (List<ESQuestionVO> group) {
        if (group == null || group.size() <= 1) return null;

        List<List<ESQuestionVO>> resultGroups = new ArrayList<>();

        // 1: contentId 去重（保留第一条）
        Map<Long, ESQuestionVO> uniqueByContentId = group.stream()
                .filter(q -> q.getContentId() != null)
                .collect(Collectors.toMap(
                        ESQuestionVO::getContentId,
                        q -> q,
                        (q1, q2) -> q1  // 重复 contentId 保留第一个
                ));

        if (uniqueByContentId.size() <= 1) return null;

        Map<Integer, List<ESQuestionVO>> typeGrouped = uniqueByContentId.values().stream()
                .collect(Collectors.groupingBy(ESQuestionVO::getType));

        for (List<ESQuestionVO> groupByType : typeGrouped.values()) {
            if (groupByType.size() <= 1) continue;

            List<ESQuestionVO> nonDuplicated = new ArrayList<>();
            List<ESQuestionVO> duplicated = new ArrayList<>();

            for (ESQuestionVO q : groupByType) {
                if (Boolean.TRUE.equals(q.getDuplicated())) {
                    duplicated.add(q);
                } else {
                    nonDuplicated.add(q);
                }
            }

            if (!nonDuplicated.isEmpty() && !duplicated.isEmpty()) {
                // 需要拆分为多个 group
                for (ESQuestionVO dup : duplicated) {
                    List<ESQuestionVO> combined = new ArrayList<>(nonDuplicated.size() + 1);
                    combined.addAll(nonDuplicated);
                    combined.add(dup);

                    resultGroups.add(combined);
                }
            } else {
                resultGroups.add(groupByType);
            }
        }
        return resultGroups;
    }


    private void saveResult1(Long userId, List<ESQuestionVO> group) {
        String groupId = String.valueOf(IdUtils.getSnowflakeId());

        String redisKey = formatGroupKey(userId, groupId);
        String json = JsonUtils.toJsonString(group);
        stringRedisTemplate.opsForValue().set(redisKey, json);
        recordGroupOrder(userId, groupId);

        Set<String> groupFps = group.stream()
                .map(q -> String.valueOf(q.getFingerprint()))
                .collect(Collectors.toSet());
        mapFingerprintsToGroup(userId, groupFps, groupId);
    }

    /**
     * 将文档追加到某个 group 中
     */
    public void appendToGroup(Long userId, String groupId, List<ESQuestionVO> newDocs) {
        String key = formatGroupKey(userId, groupId);
        try {
            String json = stringRedisTemplate.opsForValue().get(key);
            List<ESQuestionVO> group = new ArrayList<>();
            if (json != null && !json.isEmpty()) {
                group = JsonUtils.parseObject(json, new TypeReference<List<ESQuestionVO>>() {
                });
            }
            group.addAll(newDocs);

            List<List<ESQuestionVO>> lists = processData(group);
            if(lists == null) return;

            if(lists.size() == 1) {
                String json2= JsonUtils.toJsonString(lists.getFirst());
                stringRedisTemplate.opsForValue().set(key, json2);
                return;
            }

            if(lists.size() > 1){
                stringRedisTemplate.delete(key);
                removeGroupIdFromOrder(userId, groupId);
                for (List<ESQuestionVO> g : lists){
                    saveResult1(userId, g);
                }
            }
        } catch (Exception e) {
            log.error("追加文档到聚类失败", e);
        }
    }

    /**
     * 将新 groupId 添加到顺序列表头部（用于分页展示）
     */
    public void recordGroupOrder(Long userId, String groupId) {
        String key = formatOrderKey(userId);
        stringRedisTemplate.opsForList().leftPush(key, groupId); // 最新插入在前
    }

    public void removeGroupIdFromOrder(Long userId, String groupId) {
        String key = formatOrderKey(userId);
        stringRedisTemplate.opsForList().remove(key, 0, groupId);  // 0 表示删除所有匹配的 groupId
    }

    /**
     * 建立 fingerprint → groupId 的映射
     */
    public void mapFingerprintsToGroup(Long userId, Set<String> fingerprints, String groupId) {
        String key = formatFingerprintsKey(userId);
        Map<String, String> map = fingerprints.stream()
                .collect(Collectors.toMap(fp -> fp, fp -> groupId));
        stringRedisTemplate.opsForHash().putAll(key, map);
    }

    /**
     * 获取 fingerprint → groupId 映射
     */
    public Map<String, String> getFingerprintGroupMapping(Long userId, List<String> fingerprints) {
        String key = formatFingerprintsKey(userId);
        List<Object> keys = new ArrayList<>(fingerprints);
        List<Object> values = stringRedisTemplate.opsForHash().multiGet(key, keys);

        Map<String, String> result = new HashMap<>();
        for (int i = 0; i < fingerprints.size(); i++) {
            Object val = values.get(i);
            if (val != null) {
                result.put(fingerprints.get(i), val.toString());
            }
        }
        return result;
    }






    public void saveResult0(List<List<ESQuestionVO>> groups, Long userId) {
        if (groups == null || groups.isEmpty()) return;

        String redisKey = formatKey(userId);

        List<String> serializedGroups = groups.stream()
                .map(JsonUtils::toJsonString)
                .filter(Objects::nonNull)
                .toList();

        // 批量写入 Redis（右推入列表）
        stringRedisTemplate.opsForList().rightPushAll(redisKey, serializedGroups);
        // 设置过期时间
        stringRedisTemplate.expire(redisKey, Duration.ofHours(24));
    }





    public List<List<ESQuestionVO>> getGroups(Long userId) {
        String redisKey = formatKey(userId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        // 使用 Jackson 的 TypeReference 指定具体的泛型类型
        return JsonUtils.parseObject(json, new TypeReference<List<List<ESQuestionVO>>>(){});
    }

    public void set(Long userId, List<List<ESQuestionVO>> lists) {
        String redisKey = formatKey(userId);
        String json = JsonUtils.toJsonString(lists);
        stringRedisTemplate.opsForValue().set(redisKey, json, 5000, TimeUnit.SECONDS);
    }

    public PageResult<List<ESQuestionVO>> getGroupPage(Long userId, long page, long pageSize) {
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
        // 反序列化每个 JSON 字符串为 List<ESQuestionVO>
        List<List<ESQuestionVO>> groups = new ArrayList<>();
        if (groupJsons != null && !groupJsons.isEmpty()) {
            for (String json : groupJsons) {
                // 反序列化每个 JSON 字符串为 List<ESQuestionVO>
                List<ESQuestionVO> group = JsonUtils.parseObject(json, new TypeReference<List<ESQuestionVO>>() {
                });
                groups.add(group);
            }
        }
        return new PageResult<>(groups,total);
    }

    /**
     * 获取分页分组列表
     */
    public PageResult<List<ESQuestionVO>> getPagedGroups(Long userId, long page, long size) {
        String orderKey = formatOrderKey(userId);
        Long total = stringRedisTemplate.opsForList().size(orderKey);
        total = total == null ? 0L : total;

        long start = (page - 1) * size;
        long end = start + size - 1;
        // 处理start超过总数的情况
        if (start >= total) {
            return PageResult.empty();
        }

        List<String> groupIds = stringRedisTemplate.opsForList().range(orderKey, start, end);
        if (groupIds == null || groupIds.isEmpty())  return PageResult.empty();

        List<List<ESQuestionVO>> result = new ArrayList<>();
        List<String> invalidGroupIds = new ArrayList<>(); // 记录无效分组ID

        for (String groupId : groupIds) {
            String lockKey = formatGroupLockKey(userId, groupId);
            Boolean isLocked = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, "LOCKED", 5, TimeUnit.MINUTES);
            if (Boolean.FALSE.equals(isLocked)) {
                log.warn("分组{}已被其他任务锁定，跳过处理", groupId);
                continue;
            }
            String groupKey = formatGroupKey(userId, groupId);
            String json = stringRedisTemplate.opsForValue().get(groupKey);
            if (json == null) {
                invalidGroupIds.add(groupId);
                continue;
            }

            try {
                List<ESQuestionVO> group = JsonUtils.parseObject(json, new TypeReference<List<ESQuestionVO>>() {
                });
                result.add(group);
            } catch (Exception e) {
                log.error("反序列化 group 失败: groupId={}", groupId, e);
                invalidGroupIds.add(groupId);
            } finally {
                // 释放锁（若后续需重新处理，可不移除锁；若确定无效，可删除锁）
                stringRedisTemplate.delete(lockKey);
            }
        }

        // 清理无效分组ID（从orderKey中移除，避免重复处理）
        if (!invalidGroupIds.isEmpty()) {
            cleanInvalidGroups(userId, orderKey, invalidGroupIds);
        }

        return new PageResult<>(result, total);
    }

    // 清理无效分组（从orderKey列表中移除）
    private void cleanInvalidGroups(Long userId, String orderKey, List<String> invalidGroupIds) {
        try {
            // 使用Lua脚本原子性移除列表中的无效ID（避免多次IO）
            String luaScript = "local list = redis.call('LRANGE', KEYS[1], 0, -1) " +
                    "for i, v in ipairs(list) do " +
                    "   for _, invalid in ipairs(ARGV) do " +
                    "       if v == invalid then " +
                    "           redis.call('LREM', KEYS[1], 1, v) " +
                    "       end " +
                    "   end " +
                    "end " +
                    "return 1";
            DefaultRedisScript<Long> script = new DefaultRedisScript<>(luaScript, Long.class);
            stringRedisTemplate.execute(script, Collections.singletonList(orderKey),
                    (Object) invalidGroupIds.toArray(new String[0]));
            log.info("已清理无效分组ID: {}", invalidGroupIds);
        } catch (Exception e) {
            log.error("清理无效分组失败", e);
        }
    }


    public void clearGroupsForUser(Long userId) {
        // 1. 获取所有 groupId
        String orderKey = formatOrderKey(userId);
        List<String> groupIds = stringRedisTemplate.opsForList().range(orderKey, 0, -1);

        // 2. 删除所有 group 数据
        if (groupIds != null && !groupIds.isEmpty()) {
            List<String> keysToDelete = groupIds.stream()
                    .map(groupId -> formatGroupKey(userId, groupId))
                    .collect(Collectors.toList());

            stringRedisTemplate.delete(keysToDelete);
        }
        // 3. 删除 groupOrder 列表
        stringRedisTemplate.delete(orderKey);
        // 4. 删除 fingerprint 映射
        String fpMapPrefix = formatFingerprintsKey(userId);
        stringRedisTemplate.delete(fpMapPrefix);

    }


    public Boolean lock (String key, String value){
        return  stringRedisTemplate.opsForValue().setIfAbsent(key, value, 10, TimeUnit.MINUTES);
    }



    public void delete(Long userId) {
        stringRedisTemplate.delete(formatKey(userId));
        stringRedisTemplate.delete(formatFingerprintsKey(userId));
    }

    private static String formatKey(Long userId) {
        return String.format(DUPLICATE_QUESTION, userId);
    }

    private static String formatGroupKey(Long userId, String groupId) {
        return String.format(DUPLICATE_QUESTION_GROUP, userId, groupId);
    }

    private static String formatFingerprintsKey(Long userId) {
        return String.format(DUPLICATE_QUESTION_FINGERPRINTS, userId);
    }

    private static String formatOrderKey(Long userId) {
        return String.format(DUPLICATE_QUESTION_ORDER, userId);
    }

    // 锁Key生成（区分用户和分组）
    private String formatGroupLockKey(Long userId, String groupId) {
        return String.format(DUPLICATE_QUESTION_GROUP_LOCK, userId, groupId);
    }

    public String buildContentLockKey(Long contentId) {
        return String.format(DUPLICATE_QUESTION_CONTENT_LOCK, contentId);
    }

    public String buildGroupLockKey(List<ESQuestionVO> groupList) {
        String contentIds = groupList.stream()
                .map(q -> Optional.ofNullable(q.getContentId()).map(String::valueOf).orElse("null"))
                .sorted()
                .collect(Collectors.joining(","));
        return "question:group:lock:" + DigestUtils.md5DigestAsHex(contentIds.getBytes()); // MD5避免Key过长
    }

    public void releaseLocks(List<String> lockKeys, String taskId) {
        if (CollUtil.isEmpty(lockKeys)) {
            return;
        }
        for (String lockKey : lockKeys) {
            String holder = stringRedisTemplate.opsForValue().get(lockKey);
            if (taskId.equals(holder)) { // 确保只释放自己持有的锁
                stringRedisTemplate.delete(lockKey);
                log.debug("任务{}释放锁: {}", taskId, lockKey);
            }
        }
    }
}
