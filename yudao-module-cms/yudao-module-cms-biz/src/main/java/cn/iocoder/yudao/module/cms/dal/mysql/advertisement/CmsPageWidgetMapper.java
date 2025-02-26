package cn.iocoder.yudao.module.cms.dal.mysql.advertisement;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;

/**
 * 页面部件 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsPageWidgetMapper extends BaseMapperX<CmsPageWidgetDO> {

    default PageResult<CmsPageWidgetDO> selectPage(CmsPageWidgetPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsPageWidgetDO>()
                .eqIfPresent(CmsPageWidgetDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsPageWidgetDO::getCatalogId, reqVO.getCatalogId())
                .eqIfPresent(CmsPageWidgetDO::getCatalogAncestors, reqVO.getCatalogAncestors())
                .eqIfPresent(CmsPageWidgetDO::getType, reqVO.getType())
                .likeIfPresent(CmsPageWidgetDO::getName, reqVO.getName())
                .eqIfPresent(CmsPageWidgetDO::getCode, reqVO.getCode())
                .eqIfPresent(CmsPageWidgetDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CmsPageWidgetDO::getPublishPipeCode, reqVO.getPublishPipeCode())
                .eqIfPresent(CmsPageWidgetDO::getTemplate, reqVO.getTemplate())
                .eqIfPresent(CmsPageWidgetDO::getPath, reqVO.getPath())
                .eqIfPresent(CmsPageWidgetDO::getContent, reqVO.getContent())
                .betweenIfPresent(CmsPageWidgetDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsPageWidgetDO::getRemark, reqVO.getRemark())
                .orderByDesc(CmsPageWidgetDO::getId));
    }

}