package cn.iocoder.yudao.module.statistic.service.ad;

import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdViewLogDO;
import cn.iocoder.yudao.module.statistic.dal.mysql.ad.AdViewLogMapper;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.statistic.controller.admin.ad.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdClickLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.statistic.dal.mysql.ad.AdClickLogMapper;

import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.*;

/**
 * 广告点击日志 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class AdvertisementStatServiceImpl implements AdvertisementStatService {

    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHH");

    public static final String CLICK_CACHE_PREFIX = "adv:stat-click:";

    public static final String VIEW_CACHE_PREFIX = "adv:stat-view:";

    private final AdClickLogMapper clickLogMapper;

    private final AdViewLogMapper viewLogMapper;

    private final StringRedisTemplate stringRedisTemplate;

    private final CmsAdvertisementService advService;

    private final AsyncTaskManager asyncTaskManager;

    @Override
    public void adClick(AdClickLogDO clickLog) {
        Map<String, String> advMap = advService.getAdvertisementMap();
        if (Objects.isNull(advMap) || Objects.isNull(clickLog.getAdId())
                || !advMap.containsKey(clickLog.getAdId().toString())) {
            if (log.isDebugEnabled()) {
                log.debug("Cms adv click log err, invalid id: {}", clickLog.getAdId());
            }
            return;
        }
        this.asyncTaskManager.execute(() -> {
            // redis 广告小时点击数+1
            String cacheKey = CLICK_CACHE_PREFIX + clickLog.getEvtTime().format(DATE_TIME_FORMAT);
            stringRedisTemplate.opsForZSet().incrementScore(cacheKey, clickLog.getAdId().toString(), 1);
            // 记录点击日志
            this.clickLogMapper.insert(clickLog);
        });
    }

    @Override
    public void adView(AdViewLogDO viewLog) {
        Map<String, String> advMap = advService.getAdvertisementMap();
        if (Objects.isNull(advMap) || Objects.isNull(viewLog.getAdId())
                || !advMap.containsKey(viewLog.getAdId().toString())) {
            if (log.isDebugEnabled()) {
                log.debug("Cms adv view log err, invalid id: {}", viewLog.getAdId());
            }
            return;
        }
        this.asyncTaskManager.execute(() -> {
            // redis 广告日展现数+1
            String cacheKey = VIEW_CACHE_PREFIX + viewLog.getEvtTime().format(DATE_TIME_FORMAT);
            stringRedisTemplate.opsForZSet().incrementScore(cacheKey, viewLog.getAdId().toString(), 1);
            // 记录展现日志
            this.viewLogMapper.insert(viewLog);
        });
    }
}