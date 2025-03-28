package cn.iocoder.yudao.module.statistic.service.ad;

import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdViewLogDO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.statistic.controller.admin.ad.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdClickLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 广告点击日志 Service 接口
 *
 * @author Lilia
 */
public interface AdvertisementStatService {

    /**
     * 广告点击
     *
     * @param log 点击日志
     */
    void adClick(AdClickLogDO log);

    /**
     * 广告展现
     *
     * @param log 展现日志
     */
    void adView(AdViewLogDO log);

}