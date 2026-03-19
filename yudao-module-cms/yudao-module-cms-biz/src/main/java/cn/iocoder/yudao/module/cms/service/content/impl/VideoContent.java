package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.content.media.CmsVideoService;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:32
 **/
public class VideoContent extends AbstractContent<List<CmsVideoDO>> {

    /**
     * 视频类型：第三方分享
     */
    public static final String TYPE_SHARE = "SHARE";

    private CmsVideoService videoService;

    @Override
    public String getContentType() {
        return VideoContentType.ID;
    }

    @Override
    protected void add0() {
        if (!this.hasExtendEntity()) {
            return;
        }
        List<CmsVideoDO> videoList = this.getExtendEntity();
        if (StrUtils.isNotEmpty(videoList)) {
            for (int i = 0; i < videoList.size(); i++) {
                CmsVideoDO video = videoList.get(i);
                video.setId(IdUtils.getSnowflakeId());
                video.setContentId(this.getContentEntity().getId());
                video.setSiteId(this.getContentEntity().getSiteId());
                video.setSortFlag(i);
                if (!TYPE_SHARE.equals(video.getFormat())) {
                    video.setFormat(FileExUtils.getExtension(video.getPath()).toUpperCase());
                    this.getVideoService().progressVideoInfo(video);
                }
            }
            this.getVideoService().dao().saveBatch(videoList);
        }
    }

    @Override
    protected void save0() {
        // 链接或映射内容直接删除所有视频数据
        if (!this.hasExtendEntity()) {
            this.getVideoService().dao().remove(new LambdaQueryWrapper<CmsVideoDO>().eq(CmsVideoDO::getContentId,
                    this.getContentEntity().getId()));
            return;
        }
        // 视频数处理
        List<CmsVideoDO> videoList = this.getExtendEntity();
        // 先删除视频
        List<Long> updateVideoIds = videoList.stream().map(CmsVideoDO::getId)
                .filter(IdUtils::validate).toList();
        this.getVideoService().dao()
                .remove(new LambdaQueryWrapper<CmsVideoDO>()
                        .eq(CmsVideoDO::getContentId, this.getContentEntity().getId())
                        .notIn(!updateVideoIds.isEmpty(), CmsVideoDO::getId, updateVideoIds));
        // 查找剩余需要修改的视频
        Map<Long, CmsVideoDO> oldVideoMap = this.getVideoService().dao().lambdaQuery()
                .eq(CmsVideoDO::getId, this.getContentEntity().getId()).list().stream()
                .collect(Collectors.toMap(CmsVideoDO::getId, a -> a));
        // 遍历请求视频列表，修改的视频数据path变更需重新设置视频属性
        for (int i = 0; i < videoList.size(); i++) {
            CmsVideoDO video = videoList.get(i);
            if (IdUtils.validate(video.getId())) {
                CmsVideoDO dbVideo = oldVideoMap.get(video.getId());
                dbVideo.setVideoName(video.getVideoName());
                dbVideo.setDescription(video.getDescription());
                dbVideo.setSortFlag(i);
                if (!dbVideo.getPath().equals(video.getPath())) {
                    dbVideo.setPath(video.getPath());
                    dbVideo.setFormat(video.getFormat());
                    if (!TYPE_SHARE.equals(video.getFormat())) {
                        dbVideo.setFormat(FileExUtils.getExtension(dbVideo.getPath()).toUpperCase());
                        this.getVideoService().progressVideoInfo(dbVideo);
                    }
                }
                dbVideo.setCover(video.getCover());
                this.getVideoService().dao().updateById(dbVideo);
            } else {
                video.setId(IdUtils.getSnowflakeId());
                video.setContentId(this.getContentEntity().getId());
                video.setSiteId(this.getSiteId());
                video.setSortFlag(i);
                if (!TYPE_SHARE.equals(video.getFormat())) {
                    video.setFormat(FileExUtils.getExtension(video.getPath()).toUpperCase());
                    this.getVideoService().progressVideoInfo(video);
                }
                this.getVideoService().progressVideoInfo(video);
                this.getVideoService().dao().save(video);
            }
        }
    }

    @Override
    protected void delete0() {
        if (this.hasExtendEntity()) {
            this.getVideoService().dao().deleteByContentIdAndBackup(
                    this.getContentEntity().getId(),
                    this.getOperatorUName()
            );
        }
    }

    @Override
    public void copyTo0(CmsContentDO newContent, Integer copyType) {
        if (this.hasExtendEntity() && ContentCopyType.isIndependence(copyType)) {
            List<CmsVideoDO> videoList = this.getVideoService().getAlbumVideoList(this.getContentEntity().getId());
            for (CmsVideoDO video : videoList) {
                video.setId(IdUtils.getSnowflakeId());
                video.setContentId(newContent.getId());
                video.setSiteId(newContent.getSiteId());
                this.getVideoService().dao().save(video);
            }
        }
    }

    private CmsVideoService getVideoService() {
        if (this.videoService == null) {
            this.videoService = SpringUtils.getBean(CmsVideoService.class);
        }
        return this.videoService;
    }

    @Override
    public void moveTo0() {}
}
