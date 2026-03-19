package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsAdvertisementMapper;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceStat;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 自定义区块资源引用统计
 * @date 2025/4/12 05:37
 **/
@RequiredArgsConstructor
@Component(CmsResourceStat.BEAN_PREFIX + AdvResourceStat.TYPE)
public class AdvResourceStat implements CmsResourceStat {

    public static final String TYPE = "Adv";

    private final CmsAdvertisementMapper advertisementMapper;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void statQuotedResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 1000;
        long lastId = 0L;
        int count = 0;
        long total = advertisementMapper.selectCount(CmsAdvertisementDO::getSiteId, siteId);
        while (true) {
            LambdaQueryWrapper<CmsAdvertisementDO> q = new LambdaQueryWrapper<CmsAdvertisementDO>()
                    .select(List.of(CmsAdvertisementDO::getResourcePath))
                    .eq(CmsAdvertisementDO::getSiteId, siteId)
                    .gt(CmsAdvertisementDO::getId, lastId)
                    .orderByAsc(CmsAdvertisementDO::getId);
            Page<CmsAdvertisementDO> page = advertisementMapper.selectPage(new Page<>(0, pageSize, false), q);
            for (CmsAdvertisementDO advertisement : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计广告资源引用：" + count + " / " + total + "]");
                lastId = advertisement.getId();
                InternalURL internalURL = InternalUrlUtils.parseInternalUrl(advertisement.getResourcePath());
                if (Objects.nonNull(internalURL)) {
                    quotedResources.compute(internalURL.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
                }
                AsyncTaskManager.checkInterrupt();
                count++;
            }
            if (page.getRecords().size() < pageSize) {
                break;
            }
        }
    }
}
