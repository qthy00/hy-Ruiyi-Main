package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.module.cms.dal.dao.CmsAudioDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsVideoDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import cn.iocoder.yudao.module.cms.service.content.impl.VideoContent;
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
 * @Description 音视频内容资源引用统计
 * @date 2025/4/12 06:03 
 **/
@RequiredArgsConstructor
@Component(CmsResourceStat.BEAN_PREFIX + MediaResourceStat.TYPE)
public class MediaResourceStat implements CmsResourceStat {

    public static final String TYPE = "Media";

    private final CmsVideoDAO videoDao;

    private final CmsAudioDAO audioDAO;

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void statQuotedResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        statAudioResource(siteId, quotedResources);
        statVideoResource(siteId, quotedResources);
    }

    private void statAudioResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 1000;
        long lastId = 0L;
        int count = 0;
        long total = audioDAO.lambdaQuery().eq(CmsAudioDO::getSiteId, siteId).count();
        while (true) {
            LambdaQueryWrapper<CmsAudioDO> q = new LambdaQueryWrapper<CmsAudioDO>()
                    .select(List.of(CmsAudioDO::getDownloadUrl))
                    .eq(CmsAudioDO::getSiteId, siteId)
                    .gt(CmsAudioDO::getId, lastId)
                    .orderByAsc(CmsAudioDO::getId);
            Page<CmsAudioDO> page = audioDAO.page(new Page<>(0, pageSize, false), q);
            for (CmsAudioDO audio : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计音频资源引用：" + count + " / " + total + "]");
                lastId = audio.getId();
                // 音频
                InternalURL internalURL = InternalUrlUtils.parseInternalUrl(audio.getDownloadUrl());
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

    private void statVideoResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException {
        int pageSize = 1000;
        long lastId = 0L;
        int count = 0;
        long total = videoDao.lambdaQuery().eq(CmsVideoDO::getSiteId, siteId).count();
        while (true) {
            LambdaQueryWrapper<CmsVideoDO> q = new LambdaQueryWrapper<CmsVideoDO>()
                    .select(List.of(CmsVideoDO::getPath, CmsVideoDO::getCover))
                    .eq(CmsVideoDO::getSiteId, siteId)
                    .gt(CmsVideoDO::getId, lastId)
                    .orderByAsc(CmsVideoDO::getId);
            Page<CmsVideoDO> page = videoDao.page(new Page<>(0, pageSize, false), q);
            for (CmsVideoDO video : page.getRecords()) {
                AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
                        "正在统计视频资源引用：" + count + " / " + total + "]");
                lastId = video.getId();
                // 视频封面
                InternalURL internalURL = InternalUrlUtils.parseInternalUrl(video.getCover());
                if (Objects.nonNull(internalURL)) {
                    quotedResources.compute(internalURL.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
                }
                // 视频
                if (!VideoContent.TYPE_SHARE.equals(video.getFormat())) {
                    internalURL = InternalUrlUtils.parseInternalUrl(video.getPath());
                    if (Objects.nonNull(internalURL)) {
                        quotedResources.compute(internalURL.getId(), (k, v) -> Objects.isNull(v) ? 1 : v + 1);
                    }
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
