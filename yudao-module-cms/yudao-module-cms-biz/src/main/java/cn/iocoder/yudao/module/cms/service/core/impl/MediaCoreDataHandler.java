package cn.iocoder.yudao.module.cms.service.core.impl;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import cn.iocoder.yudao.module.cms.service.core.ICoreDataHandler;
import cn.iocoder.yudao.module.cms.service.content.media.CmsAudioService;
import cn.iocoder.yudao.module.cms.service.content.media.CmsVideoService;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteExportContext;
import cn.iocoder.yudao.module.cms.service.site.impl.SiteImportContext;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

/**
 * @author Lilia
 * @Description 音视频内容核心数据处理器
 * @date 2025/3/14 16:59
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class MediaCoreDataHandler implements ICoreDataHandler {

    private final CmsAudioService audioService;

    private final CmsVideoService videoService;

    @Override
    public void onSiteExport(SiteExportContext context) {
        // cms_audio
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出音频内容数据");
        int pageSize = 200;
        long offset = 0;
        int fileIndex = 1;
        while (true) {
            LambdaQueryWrapper<CmsAudioDO> q = new LambdaQueryWrapper<CmsAudioDO>()
                    .eq(CmsAudioDO::getSiteId, context.getSite().getId())
                    .gt(CmsAudioDO::getId, offset)
                    .orderByAsc(CmsAudioDO::getId);
            Page<CmsAudioDO> page = audioService.dao().page(new Page<>(1, pageSize, false), q);
            if (!page.getRecords().isEmpty()) {
                context.saveData(CmsAudioDO.TABLE_NAME, JsonUtils.toJsonString(page.getRecords()), fileIndex);
                if (page.getRecords().size() < pageSize) {
                    break;
                }
                offset = page.getRecords().get(page.getRecords().size() - 1).getContentId();
                fileIndex++;
            } else {
                break;
            }
        }
        // cms_video
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导出视频频内容数据");
        offset = 0;
        fileIndex = 1;
        while (true) {
            LambdaQueryWrapper<CmsVideoDO> q = new LambdaQueryWrapper<CmsVideoDO>()
                    .eq(CmsVideoDO::getSiteId, context.getSite().getId())
                    .gt(CmsVideoDO::getId, offset)
                    .orderByAsc(CmsVideoDO::getId);
            Page<CmsVideoDO> page = videoService.dao().page(new Page<>(1, pageSize, false), q);
            if (!page.getRecords().isEmpty()) {
                context.saveData(CmsVideoDO.TABLE_NAME, JsonUtils.toJsonString(page.getRecords()), fileIndex);
                if (page.getRecords().size() < pageSize) {
                    break;
                }
                offset = page.getRecords().get(page.getRecords().size() - 1).getContentId();
                fileIndex++;
            } else {
                break;
            }
        }
    }

    @Override
    public void onSiteImport(SiteImportContext context) {
        // cms_audio
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入音频内容数据");
        List<File> files = context.readDataFiles(CmsAudioDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsAudioDO> list = JsonUtils.parseArray(f, CmsAudioDO.class);
            for (CmsAudioDO data : list) {
                Long oldAudioId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setSiteId(context.getSite().getId());
                    data.setContentId(context.getContentIdMap().get(data.getContentId()));
                    data.setCreator(context.getOperator());
                    data.setDownloadUrl(context.dealInternalUrl(data.getDownloadUrl()));
                    audioService.dao().save(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入音频内容数据`" + oldAudioId + "`失败：" + e.getMessage());
                    log.error("Import cms_audio failed: {}", data.getId(), e);
                }
            }
        });
        // cms_video
        AsyncTaskManager.setTaskTenPercentProgressInfo("正在导入视频内容数据");
        files = context.readDataFiles(CmsVideoDO.TABLE_NAME);
        files.forEach(f -> {
            List<CmsVideoDO> list = JsonUtils.parseArray(f, CmsVideoDO.class);
            for (CmsVideoDO data : list) {
                Long oldVideoId = data.getId();
                try {
                    data.setId(IdUtils.getSnowflakeId());
                    data.setCover(context.dealInternalUrl(data.getCover()));
                    data.setSiteId(context.getSite().getId());
                    data.setContentId(context.getContentIdMap().get(data.getContentId()));
                    data.setCreator(context.getOperator());
                    data.setPath(context.dealInternalUrl(data.getPath()));
                    videoService.dao().save(data);
                } catch (Exception e) {
                    AsyncTaskManager.addErrMessage("导入视频内容数据`" + oldVideoId + "`失败：" + e.getMessage());
                    log.error("Import cms_video failed: {}", data.getId(), e);
                }
            }
        });
    }
}
