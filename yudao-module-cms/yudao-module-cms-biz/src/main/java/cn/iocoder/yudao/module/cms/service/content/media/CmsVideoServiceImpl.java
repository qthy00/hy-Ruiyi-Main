package cn.iocoder.yudao.module.cms.service.content.media;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dao.BCmsVideoDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsVideoDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsVideoMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.CmsVideoMapper;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Resource;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.MediaUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.infra.enums.FileStorageTypeConstants;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;
import ws.schild.jave.EncoderException;
import ws.schild.jave.info.MultimediaInfo;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Objects;

/**
 * 视频 Service 实现类
 *
 * @author Lilia
 */
@Service
@RequiredArgsConstructor
public class CmsVideoServiceImpl implements CmsVideoService {

    private final BCmsVideoDAO backupDAO;

    private final CmsVideoMapper videoMapper;

    private final BCmsVideoMapper backupMapper;

    private final CmsResourceService resourceService;

    @Override
    public CmsVideoDAO dao() {
        return new CmsVideoDAO(videoMapper, backupMapper, backupDAO );
    }

    @Override
    public List<CmsVideoDO> getAlbumVideoList(Long contentId) {
        return this.dao().lambdaQuery().eq(CmsVideoDO::getContentId, contentId).list();
    }

    /**
     * 处理视频信息
     */
    @Override
    public void progressVideoInfo(CmsVideoDO video) {
        video.setDuration(-1L);
        video.setWidth(0);
        video.setHeight(0);
        video.setBitRate(-1);
        video.setFrameRate("-1");
        String url = InternalUrlUtils.getActualPreviewUrl(video.getPath());
        MultimediaInfo multimediaInfo = MediaUtils.getMultimediaInfo(url);
        if (Objects.nonNull(multimediaInfo)) {
            video.setFormat(multimediaInfo.getFormat());
            video.setDuration(multimediaInfo.getDuration());
            video.setWidth(multimediaInfo.getVideo().getSize().getWidth());
            video.setHeight(multimediaInfo.getVideo().getSize().getHeight());
            video.setVideoDecoder(multimediaInfo.getVideo().getDecoder());
            video.setBitRate(multimediaInfo.getVideo().getBitRate());
            video.setFrameRate(String.valueOf(multimediaInfo.getVideo().getFrameRate()));
        }
    }

    @Override
    public CmsResourceDO videoScreenshot(CmsSiteDO site, String videoPath, Long timestamp)
            throws EncoderException, IOException {
        String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
        if(InternalUrlUtils.isInternalUrl(videoPath)) {
            InternalURL internalURL = InternalUrlUtils.parseInternalUrl(videoPath);
            if (Objects.isNull(internalURL)) {
                throw new RuntimeException("InternalUrl parse failed.");
            }
            String storageType = internalURL.getParams().get(InternalDataType_Resource.InternalUrl_Param_StorageType);
            if (FileStorageTypeConstants.LOCAL.equals(storageType)) {
                videoPath = siteResourceRoot + internalURL.getPath();
            } else {
                IInternalDataType idt = ContentCoreUtils.getInternalDataType(InternalDataType_Resource.ID);
                videoPath = idt.getLink(internalURL, 1, "", false);
            }
        }

        File screenshotFile = new File(siteResourceRoot + "tmp/video_screenshot/" + IdUtils.simpleUUID() + ".jpg");
        FileUtils.forceMkdirParent(screenshotFile);

        try {
            if (ServletUtils.isHttpUrl(videoPath)) {
                MediaUtils.generateRemoteVideoScreenshot(new URL(videoPath), screenshotFile, timestamp);
            } else {
                MediaUtils.generateVideoScreenshot(new File(videoPath), screenshotFile, timestamp);
            }
            // imgResource.setSrc(this.resourceService.getResourceLink(imgResource, null, true));
            // imgResource.setInternalUrl(InternalDataType_Resource.getInternalUrl(imgResource));
            return this.resourceService.addImageFromFile(site, screenshotFile);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } finally {
            if (screenshotFile.exists()) {
                FileUtils.delete(screenshotFile);
            }
        }
    }




}