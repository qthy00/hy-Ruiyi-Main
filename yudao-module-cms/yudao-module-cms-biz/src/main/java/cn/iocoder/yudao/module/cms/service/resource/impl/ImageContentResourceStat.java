package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import cn.iocoder.yudao.module.cms.service.content.media.CmsImageService;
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
 * @Description 图集内容资源引用统计
 * @date 2025/4/12 06:02 
 **/
@RequiredArgsConstructor
@Component(CmsResourceStat.BEAN_PREFIX + ImageContentResourceStat.TYPE)
public class ImageContentResourceStat implements CmsResourceStat {

    public static final String TYPE = "ImageContent";

    private final CmsImageService imageService;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void statQuotedResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 1000;
        long lastId = 0L;
        int count = 0;
        long total = imageService.dao().lambdaQuery().select(List.of()).eq(CmsImageDO::getSiteId, siteId).count();
        while (true) {
            LambdaQueryWrapper<CmsImageDO> q = new LambdaQueryWrapper<CmsImageDO>()
                    .select(List.of(CmsImageDO::getPath))
                    .eq(CmsImageDO::getSiteId, siteId)
                    .gt(CmsImageDO::getId, lastId)
                    .orderByAsc(CmsImageDO::getId);
            Page<CmsImageDO> page = imageService.dao().page(new Page<>(0, pageSize, false), q);
            for (CmsImageDO image : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计图集内容资源引用：" + count + " / " + total + "]");
                lastId = image.getId();
                InternalURL internalURL = InternalUrlUtils.parseInternalUrl(image.getPath());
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
