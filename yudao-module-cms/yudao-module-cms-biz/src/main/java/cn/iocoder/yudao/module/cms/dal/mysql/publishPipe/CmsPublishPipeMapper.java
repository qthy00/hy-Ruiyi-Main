package cn.iocoder.yudao.module.cms.dal.mysql.publishPipe;

import java.util.*;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.*;

/**
 * 发布通道 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsPublishPipeMapper extends BaseMapperX<CmsPublishPipeDO> {

    default PageResult<CmsPublishPipeDO> selectPage(CmsPublishPipePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsPublishPipeDO>()
                .eqIfPresent(CmsPublishPipeDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(CmsPublishPipeDO::getName, reqVO.getName())
                .eqIfPresent(CmsPublishPipeDO::getCode, reqVO.getCode())
                .eqIfPresent(CmsPublishPipeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CmsPublishPipeDO::getSort, reqVO.getSort())
                .betweenIfPresent(CmsPublishPipeDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsPublishPipeDO::getRemark, reqVO.getRemark())
                .orderByDesc(CmsPublishPipeDO::getId));
    }


    default List<CmsPublishPipeDO> selectList(Long siteId, Integer status){
        return selectList(new LambdaQueryWrapperX<CmsPublishPipeDO>()
                .eq(CmsPublishPipeDO::getSiteId, siteId)
                .eqIfPresent(CmsPublishPipeDO::getStatus, status)
                .orderByAsc(CmsPublishPipeDO::getSort));
    }
}