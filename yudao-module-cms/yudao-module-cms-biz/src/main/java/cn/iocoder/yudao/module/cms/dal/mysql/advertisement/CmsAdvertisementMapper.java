package cn.iocoder.yudao.module.cms.dal.mysql.advertisement;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;

/**
 * 广告 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsAdvertisementMapper extends BaseMapperX<CmsAdvertisementDO> {

    default PageResult<CmsAdvertisementDO> selectPage(CmsAdvertisementPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsAdvertisementDO>()
                .eqIfPresent(CmsAdvertisementDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsAdvertisementDO::getAdSpaceId, reqVO.getAdSpaceId())
                .eqIfPresent(CmsAdvertisementDO::getType, reqVO.getType())
                .likeIfPresent(CmsAdvertisementDO::getName, reqVO.getName())
                .eqIfPresent(CmsAdvertisementDO::getWeight, reqVO.getWeight())
                .eqIfPresent(CmsAdvertisementDO::getKeywords, reqVO.getKeywords())
                .eqIfPresent(CmsAdvertisementDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CmsAdvertisementDO::getOnlineDate, reqVO.getOnlineDate())
                .betweenIfPresent(CmsAdvertisementDO::getOfflineDate, reqVO.getOfflineDate())
                .eqIfPresent(CmsAdvertisementDO::getRedirectUrl, reqVO.getRedirectUrl())
                .eqIfPresent(CmsAdvertisementDO::getResourcePath, reqVO.getResourcePath())
                .betweenIfPresent(CmsAdvertisementDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsAdvertisementDO::getRemark, reqVO.getRemark())
                .orderByDesc(CmsAdvertisementDO::getId));
    }

}