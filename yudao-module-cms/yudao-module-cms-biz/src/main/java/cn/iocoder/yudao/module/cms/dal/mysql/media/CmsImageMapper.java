package cn.iocoder.yudao.module.cms.dal.mysql.media;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.media.CmsImageDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.media.vo.*;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 图片 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsImageMapper")
public interface CmsImageMapper extends BaseMapperX<CmsImageDO> {

    default PageResult<CmsImageDO> selectPage(CmsImagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsImageDO>()
                .eqIfPresent(CmsImageDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsImageDO::getContentId, reqVO.getContentId())
                .eqIfPresent(CmsImageDO::getTitle, reqVO.getTitle())
                .eqIfPresent(CmsImageDO::getDescription, reqVO.getDescription())
                .likeIfPresent(CmsImageDO::getFileName, reqVO.getFileName())
                .eqIfPresent(CmsImageDO::getPath, reqVO.getPath())
                .eqIfPresent(CmsImageDO::getImageType, reqVO.getImageType())
                .eqIfPresent(CmsImageDO::getFileSize, reqVO.getFileSize())
                .eqIfPresent(CmsImageDO::getWidth, reqVO.getWidth())
                .eqIfPresent(CmsImageDO::getHeight, reqVO.getHeight())
                .eqIfPresent(CmsImageDO::getRedirectUrl, reqVO.getRedirectUrl())
                .eqIfPresent(CmsImageDO::getHitCount, reqVO.getHitCount())
                .eqIfPresent(CmsImageDO::getSortFlag, reqVO.getSortFlag())
                .betweenIfPresent(CmsImageDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsImageDO::getRemark, reqVO.getRemark())
                .orderByDesc(CmsImageDO::getId));
    }

}