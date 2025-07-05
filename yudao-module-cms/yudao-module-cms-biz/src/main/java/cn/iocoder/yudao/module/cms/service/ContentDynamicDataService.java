package cn.iocoder.yudao.module.cms.service;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentDynamicDataVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Update;
import org.apache.poi.ss.formula.functions.T;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Lilia
 * @Description 内容动态数据服务类
 * @date 2025/3/21 15:45
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentDynamicDataService {

    /**
     * 内容浏览次数缓存KEY
     */
    private static final String CONTENT_DYNAMIC_DATA_CACHE = "cms:content:dynamic";
    //private static final ConcurrentHashMap<Long, ContentDynamicDataVO> dynamicUpdates = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, ConcurrentHashMap<Long, ContentDynamicDataVO>> tenantDynamicUpdates = new ConcurrentHashMap<>();

    private final CmsContentService contentService;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedissonClient redissonClient;
    private final CmsToolsService toolsService;

    public void increaseFavoriteCount(Long contentId) {
        this.updateContentDynamicData(contentId, ContentDynamicDataVO.DynamicDataType.Favorite, true);
    }

    public void decreaseFavoriteCount(Long contentId) {
        this.updateContentDynamicData(contentId, ContentDynamicDataVO.DynamicDataType.Favorite, false);
    }

    public void increaseCommentCount(Long contentId) {
        this.updateContentDynamicData(contentId, ContentDynamicDataVO.DynamicDataType.Comment, true);
    }

    public void decreaseCommentCount(Long contentId) {
        this.updateContentDynamicData(contentId, ContentDynamicDataVO.DynamicDataType.Comment, false);
    }

    public void increaseLikeCount(Long contentId) {
        this.updateContentDynamicData(contentId, ContentDynamicDataVO.DynamicDataType.Like, true);
    }

    public void decreaseLikeCount(Long contentId) {
        this.updateContentDynamicData(contentId, ContentDynamicDataVO.DynamicDataType.Like, false);
    }

    public void increaseViewCount(Long contentId) {
        this.updateContentDynamicData(contentId, ContentDynamicDataVO.DynamicDataType.View, true);
    }

    public void increaseToolUsage(Long contentId) {
        this.updateContentDynamicData(contentId, ContentDynamicDataVO.DynamicDataType.ToolUsage, true);
    }

    public List<Object> getMultiCacheMapValue(final String key, final Collection<String> hKeys) {
        HashOperations<String, Object, Object> opsForHash = stringRedisTemplate.opsForHash();
        return opsForHash.multiGet(key, Collections.singleton(hKeys));
    }

    public String getCacheMapValue(final String key, final String hKey) {
        HashOperations<String, String, String> opsForHash = stringRedisTemplate.opsForHash();
        return opsForHash.get(key, hKey);
    }

    public void setCacheMapValue(final String key, final String hKey, final ContentDynamicDataVO value) {
        String jsonValue = JsonUtils.toJsonString(value);
        stringRedisTemplate.opsForHash().put(key, hKey, jsonValue);
    }


    public List<ContentDynamicDataVO> getContentDynamicDataList(List<String> contentIds) {
        if (contentIds.isEmpty()) {
            return List.of();
        }
        List<ContentDynamicDataVO> values = new ArrayList<>(contentIds.size());
        List<String> findContentIds = new ArrayList<>();
        getMultiCacheMapValue(CONTENT_DYNAMIC_DATA_CACHE, contentIds).forEach(o -> {
            if (o != null) {
                ContentDynamicDataVO vo = (ContentDynamicDataVO) o;
                values.add(vo);
                findContentIds.add(vo.getContentId().toString());
            }
        });
        contentIds.forEach(contentId -> {
            if (!findContentIds.contains(contentId)) {
                CmsContentDO content = this.contentService.dao().getById(contentId);
                if (content != null) {
                    ContentDynamicDataVO data = new ContentDynamicDataVO(content);
                    this.setCacheMapValue(CONTENT_DYNAMIC_DATA_CACHE, contentId, data);
                    values.add(data);
                }
            }
        });
        return values;
    }

    /**
     * 更新内容动态数据缓存
     *
     * @param contentId
     * @param type
     * @return
     */
    private void updateContentDynamicData(Long contentId, ContentDynamicDataVO.DynamicDataType type, boolean increase) {
        if (!IdUtils.validate(contentId)) {
            return;
        }
        RLock lock = redissonClient.getLock("ContentView-" + contentId);
        lock.lock();
        try {
            ContentDynamicDataVO data;
            String json = this.getCacheMapValue(CONTENT_DYNAMIC_DATA_CACHE, contentId.toString());
            if (Objects.isNull(json)) {
                CmsContentDO content = this.contentService.dao().getById(contentId);
                if (Objects.isNull(content)) {
                    return;
                }

                if(type.equals(ContentDynamicDataVO.DynamicDataType.ToolUsage)){
                    CmsToolsDO toolsDO = this.toolsService.dao().getById(contentId);
                    data = new ContentDynamicDataVO(content, toolsDO.getUsageCount());
                }else{
                    data = new ContentDynamicDataVO(content);
                }

            }else{
                data = JsonUtils.parseObject(json, new TypeReference<ContentDynamicDataVO>() {});
            }
            if (increase) {
                data.increase(type);
            } else {
                data.decrease(type);
            }

            this.setCacheMapValue(CONTENT_DYNAMIC_DATA_CACHE, contentId.toString(), data);

            Long tenantId = TenantContextHolder.getTenantId();
            tenantDynamicUpdates
                    .computeIfAbsent(tenantId, id -> new ConcurrentHashMap<>())
                    .put(contentId, data);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 每5分钟更新记录的动态数据缓存到数据库
     */
    public void saveDynamicDataToDB() {
        Long tenantId = TenantContextHolder.getTenantId();
        ConcurrentHashMap<Long, ContentDynamicDataVO> updates = tenantDynamicUpdates.remove(tenantId);
        if (updates == null || updates.isEmpty()) {
            return;
        }
        updates.forEach((contentId, data) -> {
            if (data != null) {
                this.contentService.dao().lambdaUpdate().set(CmsContentDO::getFavoriteCount, data.getFavorites())
                        .set(CmsContentDO::getLikeCount, data.getLikes())
                        .set(CmsContentDO::getCommentCount, data.getComments())
                        .set(CmsContentDO::getViewCount, data.getViews())
                        .eq(CmsContentDO::getId, data.getContentId())
                        .update();

                if(IdUtils.validate(data.getUsage())) {
                    toolsService.dao().lambdaUpdate().set(CmsToolsDO::getUsageCount, data.getUsage())
                            .eq(CmsToolsDO::getContentId, data.getContentId())
                            .update();
                }
            }
        });
    }

    @PreDestroy
    public void preDestroy() {
        log.info("Update content dynamic data to database.");
        this.saveDynamicDataToDB();
    }
}
