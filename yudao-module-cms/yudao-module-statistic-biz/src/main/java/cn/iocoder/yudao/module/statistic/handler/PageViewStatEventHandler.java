package cn.iocoder.yudao.module.statistic.handler;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import cn.iocoder.yudao.module.stat.core.IStatEventHandler;
import cn.iocoder.yudao.module.stat.core.StatEvent;
import cn.iocoder.yudao.module.statistic.dal.dataobject.siteVisitLog.CmsSiteVisitLogDO;
import cn.iocoder.yudao.module.statistic.dal.mysql.siteVisitLog.CmsSiteVisitLogMapper;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 15:29
 **/
@RequiredArgsConstructor
@Component(IStatEventHandler.BEAN_PREFIX + PageViewStatEventHandler.TYPE)
public class PageViewStatEventHandler implements IStatEventHandler {

    public static final String TYPE = "pv";

    static final String CACHE_PREFIX = "cms:stat:pv:";

    private final AsyncTaskManager asyncTaskManager;

    private final CmsSiteVisitLogMapper siteVisitLogMapper;

    private final ContentDynamicDataService contentDynamicDataService;

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void handle(StatEvent event) {
        CmsSiteVisitLogDO log = parseSiteVisitLog(event);
        // 更新Redis数据
        this.stringRedisTemplate.opsForValue().increment(CACHE_PREFIX + log.getUri());
        // 更新内容浏览量
        if (IdUtils.validate(log.getContentId())) {
            contentDynamicDataService.increaseViewCount(log.getContentId());
        }
        asyncTaskManager.execute(() -> siteVisitLogMapper.insert(log));
    }

    private CmsSiteVisitLogDO parseSiteVisitLog(StatEvent event) {
        // 记录PV日志
        CmsSiteVisitLogDO log = new CmsSiteVisitLogDO();
        log.setLogId(IdUtils.getSnowflakeId());
        log.setSiteId(event.getData().get("sid").asLong());
        log.setCatalogId(event.getData().get("cid").asLong(0));
        log.setContentId(event.getData().get("id").asLong(0));

        log.setHost(event.getRequestData().getHost());
        log.setUri(event.getRequestData().getUri());
        log.setIp(event.getRequestData().getIp());
        log.setAddress(event.getRequestData().getAddress());
        log.setReferer(event.getRequestData().getReferer());
        log.setLocale(event.getRequestData().getLocale());

        log.setUserAgent(event.getRequestData().getUserAgent());
        log.setBrowser(event.getRequestData().getBrowser());
        log.setOs(event.getRequestData().getOs());
        log.setDeviceType(event.getRequestData().getDeviceType());

        log.setEvtTime(event.getEvtTime());
        return log;
    }
}

