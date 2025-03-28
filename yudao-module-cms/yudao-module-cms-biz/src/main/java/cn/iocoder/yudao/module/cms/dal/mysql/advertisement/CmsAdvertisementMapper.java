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
                .eq(CmsAdvertisementDO::getAdSpaceId, reqVO.getAdSpaceId())
                .likeIfPresent(CmsAdvertisementDO::getName, reqVO.getName())
                .eqIfPresent(CmsAdvertisementDO::getStatus, reqVO.getStatus())
                .orderByDesc(CmsAdvertisementDO::getCreateTime));
    }

}