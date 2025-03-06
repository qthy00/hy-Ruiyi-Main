package cn.iocoder.yudao.module.cms.service.media;

import cn.iocoder.yudao.module.cms.dal.dao.CmsArticleDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsAudioDAO;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.MediaUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsAudioDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.media.CmsAudioMapper;
import ws.schild.jave.info.MultimediaInfo;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 音频 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsAudioServiceImpl implements CmsAudioService {


    private final CmsAudioMapper audioMapper;

    private final CmsAudioDAO dao;

    @Override
    public CmsAudioDAO dao() {
        return dao;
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
        String url = InternalUrlUtils.getActualPreviewUrl(audio.getPath());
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


    @Override
    public Long createAudio(CmsAudioSaveReqVO createReqVO) {
        // 插入
        CmsAudioDO audio = BeanUtils.toBean(createReqVO, CmsAudioDO.class);
        audioMapper.insert(audio);
        // 返回
        return audio.getId();
    }

    @Override
    public void updateAudio(CmsAudioSaveReqVO updateReqVO) {
        // 校验存在
        validateAudioExists(updateReqVO.getId());
        // 更新
        CmsAudioDO updateObj = BeanUtils.toBean(updateReqVO, CmsAudioDO.class);
        audioMapper.updateById(updateObj);
    }

    @Override
    public void deleteAudio(Long id) {
        // 校验存在
        validateAudioExists(id);
        // 删除
        audioMapper.deleteById(id);
    }

    private void validateAudioExists(Long id) {
        if (audioMapper.selectById(id) == null) {
            throw exception(AUDIO_NOT_EXISTS);
        }
    }

    @Override
    public CmsAudioDO getAudio(Long id) {
        return audioMapper.selectById(id);
    }

    @Override
    public PageResult<CmsAudioDO> getAudioPage(CmsAudioPageReqVO pageReqVO) {
        return audioMapper.selectPage(pageReqVO);
    }

}