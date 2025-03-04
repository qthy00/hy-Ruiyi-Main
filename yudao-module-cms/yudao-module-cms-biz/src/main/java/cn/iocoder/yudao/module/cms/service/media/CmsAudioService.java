package cn.iocoder.yudao.module.cms.service.media;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsAudioDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 音频 Service 接口
 *
 * @author Lilia
 */
public interface CmsAudioService {

    /**
     * 创建音频
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createAudio(@Valid CmsAudioSaveReqVO createReqVO);

    /**
     * 更新音频
     *
     * @param updateReqVO 更新信息
     */
    void updateAudio(@Valid CmsAudioSaveReqVO updateReqVO);

    /**
     * 删除音频
     *
     * @param id 编号
     */
    void deleteAudio(Long id);

    /**
     * 获得音频
     *
     * @param id 编号
     * @return 音频
     */
    CmsAudioDO getAudio(Long id);

    /**
     * 获得音频分页
     *
     * @param pageReqVO 分页查询
     * @return 音频分页
     */
    PageResult<CmsAudioDO> getAudioPage(CmsAudioPageReqVO pageReqVO);

}