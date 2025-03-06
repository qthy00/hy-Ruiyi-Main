package cn.iocoder.yudao.module.cms.dal.mysql.media;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsVideoDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 视频 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsVideoMapper")
public interface CmsVideoMapper extends BaseMapperX<CmsVideoDO> {

    default PageResult<CmsVideoDO> selectPage(CmsVideoPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsVideoDO>()
                .eqIfPresent(CmsVideoDO::getContentId, reqVO.getContentId())
                .eqIfPresent(CmsVideoDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsVideoDO::getTitle, reqVO.getTitle())
                .eqIfPresent(CmsVideoDO::getDescription, reqVO.getDescription())
                .eqIfPresent(CmsVideoDO::getType, reqVO.getType())
                .eqIfPresent(CmsVideoDO::getPath, reqVO.getPath())
                .eqIfPresent(CmsVideoDO::getFileSize, reqVO.getFileSize())
                .eqIfPresent(CmsVideoDO::getFormat, reqVO.getFormat())
                .eqIfPresent(CmsVideoDO::getDuration, reqVO.getDuration())
                .eqIfPresent(CmsVideoDO::getDecoder, reqVO.getDecoder())
                .eqIfPresent(CmsVideoDO::getWidth, reqVO.getWidth())
                .eqIfPresent(CmsVideoDO::getHeight, reqVO.getHeight())
                .eqIfPresent(CmsVideoDO::getBitRate, reqVO.getBitRate())
                .eqIfPresent(CmsVideoDO::getFrameRate, reqVO.getFrameRate())
                .eqIfPresent(CmsVideoDO::getSortFlag, reqVO.getSortFlag())
                .betweenIfPresent(CmsVideoDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsVideoDO::getRemark, reqVO.getRemark())
                .eqIfPresent(CmsVideoDO::getCover, reqVO.getCover())
                .orderByDesc(CmsVideoDO::getId));
    }

}