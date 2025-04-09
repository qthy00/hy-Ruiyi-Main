package cn.iocoder.yudao.module.cms.service.content.media;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsAudioMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsImageMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsVideoMapper;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 09:11
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class MediaEventService {

    private final CmsImageService imageService; 
    
    private final CmsAudioService audioService; 

    private final CmsVideoService videoService;

    public void beforeSiteDelete(CmsSiteDO site) {
        Long siteId = site.getId();
        int pageSize = 500;
        // 删除音频内容数据
        try {
            long total = this.audioService.dao().lambdaQuery().eq(CmsAudioDO::getSiteId, siteId).count();
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除音频内容数据：" + (i * pageSize) + "/" + total);
                List<Long> audioIds = this.audioService.dao().lambdaQuery()
                        .select(CmsAudioDO::getId)
                        .eq(CmsAudioDO::getSiteId, siteId)
                        .page(new Page<>(0, pageSize, false))
                        .getRecords().stream().map(CmsAudioDO::getId).toList();
                this.audioService.dao().removeBatchByIds(audioIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除音频内容错误：" + e.getMessage());
            log.error("Delete cms_audio failed on site[{}] delete.", siteId, e);
        }
        try {
            BCmsAudioMapper backupMapper = this.audioService.dao().getBackupMapper();
            long total = backupMapper.selectCount(new LambdaQueryWrapper<BCmsAudio>()
                    .eq(BCmsAudio::getSiteId, siteId));
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除音频内容备份数据：" + (i * pageSize) + "/" + total);
                List<Long> backupIds = backupMapper.selectPage(
                        new Page<>(0, pageSize, false),
                        new LambdaQueryWrapper<BCmsAudio>()
                                .select(BCmsAudio::getBackupId)
                                .eq(BCmsAudio::getSiteId, siteId)

                ).getRecords().stream().map(BCmsAudio::getBackupId).toList();
                backupMapper.deleteBatchIds(backupIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除音频内容备份错误：" + e.getMessage());
            log.error("Delete backup cms_audio failed on site[{}] delete.", siteId, e);
        }
        // 删除视频内容数据
        try {
            long total = this.videoService.dao().lambdaQuery().eq(CmsVideoDO::getSiteId, siteId).count();
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除视频内容数据：" + (i * pageSize) + "/" + total);
                List<Long> audioIds = this.videoService.dao().lambdaQuery()
                        .select(CmsVideoDO::getId)
                        .eq(CmsVideoDO::getSiteId, siteId)
                        .page(new Page<>(0, pageSize, false))
                        .getRecords().stream().map(CmsVideoDO::getId).toList();
                this.videoService.dao().removeBatchByIds(audioIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除视频内容错误：" + e.getMessage());
            log.error("Delete cms_video failed on site[{}] delete.", siteId, e);
        }
        try {
            BCmsVideoMapper backupMapper = this.videoService.dao().getBackupMapper();
            long total = backupMapper.selectCount(new LambdaQueryWrapper<BCmsVideo>()
                    .eq(BCmsVideo::getSiteId, siteId));
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除视频内容备份数据：" + (i * pageSize) + "/" + total);
                List<Long> backupIds = backupMapper.selectPage(
                        new Page<>(0, pageSize, false),
                        new LambdaQueryWrapper<BCmsVideo>()
                                .select(BCmsVideo::getBackupId)
                                .eq(BCmsVideo::getSiteId, siteId)

                ).getRecords().stream().map(BCmsVideo::getBackupId).toList();
                backupMapper.deleteBatchIds(backupIds);
            }

        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除视频内容备份错误：" + e.getMessage());
            log.error("Delete backup cms_video failed on site[{}] delete.", siteId, e);
        }
        // 删除图集内容数据
        try {
            long total = this.imageService.dao().lambdaQuery()
                    .eq(CmsImageDO::getSiteId, siteId).count();
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除图片内容数据：" + (i * pageSize) + "/" + total);
                List<Long> imageIds = this.imageService.dao().lambdaQuery()
                        .select(List.of(CmsImageDO::getId))
                        .eq(CmsImageDO::getSiteId, siteId)
                        .page(new Page<>(0, pageSize, false))
                        .getRecords().stream().map(CmsImageDO::getId).toList();
                this.imageService.dao().removeBatchByIds(imageIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除图片内容错误：" + e.getMessage());
            log.error("Delete cms_image failed on site[{}] delete", siteId);
        }
        // 删除图集内容备份数据
        try {
            BCmsImageMapper backupMapper = this.imageService.dao().getBackupMapper();
            long total = backupMapper.selectCount(new LambdaQueryWrapper<BCmsImage>()
                    .eq(BCmsImage::getSiteId, siteId));
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除图片内容备份数据：" + (i * pageSize) + "/" + total);
                List<Long> backupIds = backupMapper.selectPage(
                        new Page<>(0, pageSize, false),
                        new LambdaQueryWrapper<BCmsImage>().select(List.of(BCmsImage::getId))
                                .eq(BCmsImage::getSiteId, siteId)
                ).getRecords().stream().map(BCmsImage::getBackupId).toList();
                backupMapper.deleteBatchIds(backupIds);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除图片内容备份错误：" + e.getMessage());
            log.error("Delete cms_image failed on site[{}] delete", siteId);
        }
    }

    private void deletePagedData(String dataType, Long siteId, int pageSize,
                                 Supplier<Long> countSupplier,
                                 Function<Page<Long>, List<Long>> fetchIds,
                                 Consumer<List<Long>> deleteBatch) {
        try {
            long total = countSupplier.get();
            for (long i = 0; i * pageSize < total; i++) {
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除" + dataType + "：" + (i * pageSize) + "/" + total);
                List<Long> ids = fetchIds.apply(new Page<>(0, pageSize, false));
                deleteBatch.accept(ids);
            }
        } catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除" + dataType + "错误：" + e.getMessage());
            log.error("Delete {} failed on site[{}] delete.", dataType, siteId, e);
        }
    }

}
