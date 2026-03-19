package cn.iocoder.yudao.module.cms.service.content.media;

import cn.iocoder.yudao.module.cms.dal.dao.BCmsAudioDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsAudioDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsAudioMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.CmsAudioMapper;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.MediaUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ws.schild.jave.info.MultimediaInfo;

import java.util.List;
import java.util.Objects;

/**
 * 音频 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsAudioServiceImpl implements CmsAudioService {

    private final BCmsAudioDAO backupDAO;

    private final CmsAudioMapper audioMapper;

    private final BCmsAudioMapper bAudioMapper;

    @Override
    public CmsAudioDAO dao() {
        return new CmsAudioDAO(audioMapper, bAudioMapper, backupDAO);
    }

    /**
     * 处理音频信息
     *
     * @param audio 音频数据
     */
    @Override
    public void progressAudioInfo(CmsAudioDO audio) {
        audio.setDuration(-1L);
        audio.setChannels(-1);
        audio.setBitRate(-1);
        audio.setSamplingRate(-1);
        String url = InternalUrlUtils.getActualPreviewUrl(audio.getDownloadUrl());
        MultimediaInfo multimediaInfo = MediaUtils.getMultimediaInfo(url);
        if (Objects.nonNull(multimediaInfo)) {
            audio.setFormat(multimediaInfo.getFormat());
            audio.setDuration(multimediaInfo.getDuration());
            audio.setDecoder(multimediaInfo.getAudio().getDecoder());
            audio.setChannels(multimediaInfo.getAudio().getChannels());
            audio.setBitRate(multimediaInfo.getAudio().getBitRate());
            audio.setSamplingRate(multimediaInfo.getAudio().getSamplingRate());
        }
    }


    @Override
    public List<CmsAudioDO> getAlbumAudioList(Long contentId) {
        return this.dao().lambdaQuery().eq(CmsAudioDO::getContentId, contentId).list();
    }



}