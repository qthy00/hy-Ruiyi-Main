package cn.iocoder.yudao.module.cms.service.content.media;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsAudioDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsAudioDO;

/**
 * 音频 Service 接口
 *
 * @author Lilia
 */
public interface CmsAudioService extends HasDAO<CmsAudioDAO> {

    /**
     * 获取音频集音频列表数据
     *
     * @param contentId 内容ID
     * @return 音频列表
     */
    List<CmsAudioDO> getAlbumAudioList(Long contentId);

    /**
     * 处理音频信息
     *
     * @param audio 音频数据
     */
    void progressAudioInfo(CmsAudioDO audio);

}