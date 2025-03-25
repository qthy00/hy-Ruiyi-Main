package cn.iocoder.yudao.module.statistic.service;


import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.stat.core.IStatEventHandler;
import cn.iocoder.yudao.module.stat.core.StatEvent;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdClickLogDO;
import cn.iocoder.yudao.module.statistic.service.ad.AdvertisementStatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 广告点击事件
 * @date 2025/3/25 11:21
 **/
@RequiredArgsConstructor
@Component(IStatEventHandler.BEAN_PREFIX + AdClickStatEventHandler.TYPE)
public class AdClickStatEventHandler implements IStatEventHandler {

    public static final String TYPE = "adclick";

    private final AdvertisementStatService advertisementStatService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void handle(StatEvent event) {
        AdClickLogDO log = parseLog(event);
        advertisementStatService.adClick(log);
    }

    private AdClickLogDO parseLog(StatEvent event) {
        AdClickLogDO log = new AdClickLogDO();
        log.setLogId(IdUtils.getSnowflakeId());
        log.setSiteId(event.getData().get("sid").asLong());
        log.setAdId(event.getData().get("aid").asLong());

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
