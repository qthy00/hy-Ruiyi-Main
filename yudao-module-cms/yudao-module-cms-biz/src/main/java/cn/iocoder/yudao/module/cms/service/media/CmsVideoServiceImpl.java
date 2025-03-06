package cn.iocoder.yudao.module.cms.service.media;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.module.cms.dal.dao.CmsVideoDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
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
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.media.CmsVideoMapper;
import ws.schild.jave.EncoderException;
import ws.schild.jave.info.MultimediaInfo;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 视频 Service 实现类
 *
 * @author Lilia
 */
@Service
@RequiredArgsConstructor
public class CmsVideoServiceImpl implements CmsVideoService {

    private final CmsVideoMapper videoMapper;

    private final CmsVideoDAO dao;

    private final CmsResourceService resourceService;

    @Override
    public CmsVideoDAO dao() {
        return dao;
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
        video.setFrameRate(-1);
        String url = InternalUrlUtils.getActualPreviewUrl(video.getPath());
        MultimediaInfo multimediaInfo = MediaUtils.getMultimediaInfo(url);
        if (Objects.nonNull(multimediaInfo)) {
            video.setFormat(multimediaInfo.getFormat());
            video.setDuration(multimediaInfo.getDuration());
            video.setWidth(multimediaInfo.getVideo().getSize().getWidth());
            video.setHeight(multimediaInfo.getVideo().getSize().getHeight());
            video.setDecoder(multimediaInfo.getVideo().getDecoder());
            video.setBitRate(multimediaInfo.getVideo().getBitRate());
            video.setFrameRate(Float.valueOf(multimediaInfo.getVideo().getFrameRate()).intValue());
        }
    }

    @Override
    public CmsResourceDO videoScreenshot(CmsSiteDO site, String videoPath, Long timestamp, LoginUser operator)
            throws EncoderException, IOException {
        InternalURL internalURL = InternalUrlUtils.parseInternalUrl(videoPath);
        if (Objects.isNull(internalURL)) {
            throw new RuntimeException("InternalUrl parse failed.");
        }
        String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
        String storageType = internalURL.getParams().get(InternalDataType_Resource.InternalUrl_Param_StorageType);
        if (FileStorageTypeConstants.LOCAL.equals(storageType)) {
            videoPath = siteResourceRoot + internalURL.getPath();
        } else {
            IInternalDataType idt = ContentCoreUtils.getInternalDataType(InternalDataType_Resource.ID);
            videoPath = idt.getLink(internalURL, 1, "", false);
        }
        File screenshotFile = new File(siteResourceRoot + "tmp/video_screenshot/" + IdUtils.simpleUUID() + ".jpg");
        FileUtils.forceMkdirParent(screenshotFile);

        try {
            if (ServletUtils.isHttpUrl(videoPath)) {
                MediaUtils.generateRemoteVideoScreenshot(new URL(videoPath), screenshotFile, timestamp);
            } else {
                MediaUtils.generateVideoScreenshot(new File(videoPath), screenshotFile, timestamp);
            }
            CmsResourceDO imgResource = this.resourceService.addImageFromFile(site, screenshotFile);
            imgResource.setSrc(this.resourceService.getResourceLink(imgResource, null, true));
            imgResource.setInternalUrl(InternalDataType_Resource.getInternalUrl(imgResource));
            return imgResource;
        } finally {
            if (screenshotFile.exists()) {
                FileUtils.delete(screenshotFile);
            }
        }
    }


    @Override
    public Long createVideo(CmsVideoSaveReqVO createReqVO) {
        // 插入
        CmsVideoDO video = BeanUtils.toBean(createReqVO, CmsVideoDO.class);
        videoMapper.insert(video);
        // 返回
        return video.getId();
    }

    @Override
    public void updateVideo(CmsVideoSaveReqVO updateReqVO) {
        // 校验存在
        validateVideoExists(updateReqVO.getId());
        // 更新
        CmsVideoDO updateObj = BeanUtils.toBean(updateReqVO, CmsVideoDO.class);
        videoMapper.updateById(updateObj);
    }

    @Override
    public void deleteVideo(Long id) {
        // 校验存在
        validateVideoExists(id);
        // 删除
        videoMapper.deleteById(id);
    }

    private void validateVideoExists(Long id) {
        if (videoMapper.selectById(id) == null) {
            throw exception(VIDEO_NOT_EXISTS);
        }
    }

    @Override
    public CmsVideoDO getVideo(Long id) {
        return videoMapper.selectById(id);
    }

    @Override
    public PageResult<CmsVideoDO> getVideoPage(CmsVideoPageReqVO pageReqVO) {
        return videoMapper.selectPage(pageReqVO);
    }

}