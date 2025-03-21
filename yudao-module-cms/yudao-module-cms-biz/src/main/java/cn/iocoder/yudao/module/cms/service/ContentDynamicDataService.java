package cn.iocoder.yudao.module.cms.service;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentDynamicDataVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    private final CmsContentService contentService;

    private final StringRedisTemplate stringRedisTemplate;

    private final RedissonClient redissonClient;

    private static final ConcurrentHashMap<Long, ContentDynamicDataVO> dynamicUpdates = new ConcurrentHashMap<>();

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

    public List<Object> getMultiCacheMapValue(final String key, final Collection<String> hKeys){
        HashOperations<String, Object, Object> opsForHash = stringRedisTemplate.opsForHash();
        return opsForHash.multiGet(key, Collections.singleton(hKeys));
    }

    public <T> T getCacheMapValue(final String key, final String hKey) {
        HashOperations<String, String, T> opsForHash = stringRedisTemplate.opsForHash();
        return opsForHash.get(key, hKey);
    }

    public void setCacheMapValue(final String key, final String hKey, final ContentDynamicDataVO value){
        stringRedisTemplate.opsForHash().put(key, hKey, value);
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
            ContentDynamicDataVO data = this.getCacheMapValue(CONTENT_DYNAMIC_DATA_CACHE, contentId.toString());
            if (Objects.isNull(data)) {
                CmsContentDO content = this.contentService.dao().getById(contentId);
                if (Objects.isNull(content)) {
                    return;
                }
                data = new ContentDynamicDataVO(content);
            }
            if (increase) {
                data.increase(type);
            } else {
                data.decrease(type);
            }

            this.setCacheMapValue(CONTENT_DYNAMIC_DATA_CACHE, contentId.toString(), data);
            dynamicUpdates.put(contentId, data);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 每5分钟更新记录的动态数据缓存到数据库
     */
    public void saveDynamicDataToDB() {
        dynamicUpdates.keys().asIterator().forEachRemaining(contentId -> {
            ContentDynamicDataVO data = dynamicUpdates.remove(contentId);
            if (data != null) {
                this.contentService.dao().lambdaUpdate().set(CmsContentDO::getFavoriteCount, data.getFavorites())
                        .set(CmsContentDO::getLikeCount, data.getLikes())
                        .set(CmsContentDO::getCommentCount, data.getComments())
                        .set(CmsContentDO::getViewCount, data.getViews())
                        .eq(CmsContentDO::getId, data.getContentId())
                        .update();
            }
        });
    }

    @PreDestroy
    public void preDestroy() {
        log.info("Update content dynamic data to database.");
        this.saveDynamicDataToDB();
    }
}
