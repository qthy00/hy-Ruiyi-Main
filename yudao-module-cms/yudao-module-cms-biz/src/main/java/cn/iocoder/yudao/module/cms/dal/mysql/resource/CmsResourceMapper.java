package cn.iocoder.yudao.module.cms.dal.mysql.resource;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;

/**
 * CMS资源 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsResourceMapper extends BaseMapperX<CmsResourceDO> {

    default PageResult<CmsResourceDO> selectPage(CmsResourcePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsResourceDO>()
                .eqIfPresent(CmsResourceDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsResourceDO::getResourceType, reqVO.getResourceType())
                .eqIfPresent(CmsResourceDO::getStorageType, reqVO.getStorageType())
                .likeIfPresent(CmsResourceDO::getName, reqVO.getName())
                .eqIfPresent(CmsResourceDO::getPath, reqVO.getPath())
                .eqIfPresent(CmsResourceDO::getSuffix, reqVO.getSuffix())
                .eqIfPresent(CmsResourceDO::getWidth, reqVO.getWidth())
                .eqIfPresent(CmsResourceDO::getHeight, reqVO.getHeight())
                .eqIfPresent(CmsResourceDO::getFileSize, reqVO.getFileSize())
                .eqIfPresent(CmsResourceDO::getSourceUrl, reqVO.getSourceUrl())
                .eqIfPresent(CmsResourceDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CmsResourceDO::getUsageInfo, reqVO.getUsageInfo())
                .betweenIfPresent(CmsResourceDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsResourceDO::getRemark, reqVO.getRemark())
                .orderByDesc(CmsResourceDO::getId));
    }

}