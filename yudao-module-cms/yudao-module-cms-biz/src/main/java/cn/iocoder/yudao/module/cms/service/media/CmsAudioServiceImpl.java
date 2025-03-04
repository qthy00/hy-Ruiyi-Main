package cn.iocoder.yudao.module.cms.service.media;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsAudioDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.media.CmsAudioMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 音频 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsAudioServiceImpl implements CmsAudioService {

    @Resource
    private CmsAudioMapper audioMapper;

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