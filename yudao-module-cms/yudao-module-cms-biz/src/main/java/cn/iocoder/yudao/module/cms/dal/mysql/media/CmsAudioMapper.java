package cn.iocoder.yudao.module.cms.dal.mysql.media;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsAudioDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 音频 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsAudioMapper")
public interface CmsAudioMapper extends BaseMapperX<CmsAudioDO> {

    default PageResult<CmsAudioDO> selectPage(CmsAudioPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsAudioDO>()
                .eqIfPresent(CmsAudioDO::getContentId, reqVO.getContentId())
                .eqIfPresent(CmsAudioDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsAudioDO::getTitle, reqVO.getTitle())
                .eqIfPresent(CmsAudioDO::getAuthor, reqVO.getAuthor())
                .eqIfPresent(CmsAudioDO::getDescription, reqVO.getDescription())
                .eqIfPresent(CmsAudioDO::getType, reqVO.getType())
                .eqIfPresent(CmsAudioDO::getPath, reqVO.getPath())
                .eqIfPresent(CmsAudioDO::getFileSize, reqVO.getFileSize())
                .eqIfPresent(CmsAudioDO::getFormat, reqVO.getFormat())
                .eqIfPresent(CmsAudioDO::getDuration, reqVO.getDuration())
                .eqIfPresent(CmsAudioDO::getDecoder, reqVO.getDecoder())
                .eqIfPresent(CmsAudioDO::getChannels, reqVO.getChannels())
                .eqIfPresent(CmsAudioDO::getBitRate, reqVO.getBitRate())
                .eqIfPresent(CmsAudioDO::getSamplingRate, reqVO.getSamplingRate())
                .eqIfPresent(CmsAudioDO::getSortFlag, reqVO.getSortFlag())
                .betweenIfPresent(CmsAudioDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsAudioDO::getRemark, reqVO.getRemark())
                .orderByDesc(CmsAudioDO::getId));
    }

}