package cn.iocoder.yudao.module.statistic.service;


import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import cn.iocoder.yudao.module.stat.core.IStatEventHandler;
import cn.iocoder.yudao.module.stat.core.StatEvent;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdClickLogDO;
import cn.iocoder.yudao.module.statistic.service.ad.AdvertisementStatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 广告点击事件
 * @date 2025/3/25 11:21
 **/
@Slf4j
@RequiredArgsConstructor
@Component(IStatEventHandler.BEAN_PREFIX + AdClickStatEventHandler.TYPE)
public class AdClickStatEventHandler implements IStatEventHandler {

    public static final String TYPE = "adclick";

    private final CmsAdvertisementService adService;

    private final AdvertisementStatService advertisementStatService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void handle(StatEvent event) {
        String aid = event.getData().get("aid").asText();
        Map<String, String> map = this.adService.getAdvertisementMap();
        String adName = map.get(aid);
        if (Objects.isNull(adName)) {
            log.warn("Invalid aid: {}", aid);
            return;
        }
        AdClickLogDO log = parseLog(Long.parseLong(aid), adName, event);
        advertisementStatService.adClick(log);
    }

    private AdClickLogDO parseLog(long advertiseId, String adName, StatEvent event) {
        AdClickLogDO log = new AdClickLogDO();
        log.setLogId(IdUtils.getSnowflakeId());
        log.setSiteId(event.getData().get("sid").asLong());
        log.setAdId(advertiseId);
        log.setAdName(adName);

        log.setHost(event.getRequestData().getHost());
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
