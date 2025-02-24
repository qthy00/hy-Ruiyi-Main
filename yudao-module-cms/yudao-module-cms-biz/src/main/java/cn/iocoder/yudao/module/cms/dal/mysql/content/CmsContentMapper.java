package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;

/**
 * 内容信息 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsContentMapper extends BaseMapperX<CmsContentDO> {

    default PageResult<CmsContentDO> selectPage(CmsContentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsContentDO>()
                .eqIfPresent(CmsContentDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsContentDO::getCatalogId, reqVO.getCatalogId())
                .eqIfPresent(CmsContentDO::getCatalogAncestors, reqVO.getCatalogAncestors())
                .eqIfPresent(CmsContentDO::getTopCatalog, reqVO.getTopCatalog())
                .eqIfPresent(CmsContentDO::getDeptId, reqVO.getDeptId())
                .eqIfPresent(CmsContentDO::getDeptCode, reqVO.getDeptCode())
                .eqIfPresent(CmsContentDO::getContentType, reqVO.getContentType())
                .eqIfPresent(CmsContentDO::getTitle, reqVO.getTitle())
                .eqIfPresent(CmsContentDO::getSubTitle, reqVO.getSubTitle())
                .eqIfPresent(CmsContentDO::getShortTitle, reqVO.getShortTitle())
                .eqIfPresent(CmsContentDO::getTitleStyle, reqVO.getTitleStyle())
                .eqIfPresent(CmsContentDO::getSource, reqVO.getSource())
                .eqIfPresent(CmsContentDO::getSourceUrl, reqVO.getSourceUrl())
                .eqIfPresent(CmsContentDO::getOriginal, reqVO.getOriginal())
                .eqIfPresent(CmsContentDO::getAuthor, reqVO.getAuthor())
                .eqIfPresent(CmsContentDO::getEditor, reqVO.getEditor())
                .eqIfPresent(CmsContentDO::getSummary, reqVO.getSummary())
                .eqIfPresent(CmsContentDO::getStaticPath, reqVO.getStaticPath())
                .eqIfPresent(CmsContentDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CmsContentDO::getAttributes, reqVO.getAttributes())
                .eqIfPresent(CmsContentDO::getTopFlag, reqVO.getTopFlag())
                .betweenIfPresent(CmsContentDO::getTopDate, reqVO.getTopDate())
                .eqIfPresent(CmsContentDO::getSortFlag, reqVO.getSortFlag())
                .eqIfPresent(CmsContentDO::getKeywords, reqVO.getKeywords())
                .eqIfPresent(CmsContentDO::getTags, reqVO.getTags())
                .eqIfPresent(CmsContentDO::getCopyType, reqVO.getCopyType())
                .eqIfPresent(CmsContentDO::getCopyId, reqVO.getCopyId())
                .betweenIfPresent(CmsContentDO::getPublishDate, reqVO.getPublishDate())
                .betweenIfPresent(CmsContentDO::getOfflineDate, reqVO.getOfflineDate())
                .eqIfPresent(CmsContentDO::getPublishPipe, reqVO.getPublishPipe())
                .eqIfPresent(CmsContentDO::getPublishPipeProps, reqVO.getPublishPipeProps())
                .eqIfPresent(CmsContentDO::getLinkFlag, reqVO.getLinkFlag())
                .eqIfPresent(CmsContentDO::getRedirectUrl, reqVO.getRedirectUrl())
                .eqIfPresent(CmsContentDO::getIsLock, reqVO.getIsLock())
                .eqIfPresent(CmsContentDO::getLockUser, reqVO.getLockUser())
                .eqIfPresent(CmsContentDO::getConfigProps, reqVO.getConfigProps())
                .betweenIfPresent(CmsContentDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(CmsContentDO::getRemark, reqVO.getRemark())
                .eqIfPresent(CmsContentDO::getLikeCount, reqVO.getLikeCount())
                .eqIfPresent(CmsContentDO::getCommentCount, reqVO.getCommentCount())
                .eqIfPresent(CmsContentDO::getFavoriteCount, reqVO.getFavoriteCount())
                .eqIfPresent(CmsContentDO::getViewCount, reqVO.getViewCount())
                .eqIfPresent(CmsContentDO::getContributorId, reqVO.getContributorId())
                .eqIfPresent(CmsContentDO::getSeoTitle, reqVO.getSeoTitle())
                .eqIfPresent(CmsContentDO::getSeoKeywords, reqVO.getSeoKeywords())
                .eqIfPresent(CmsContentDO::getSeoDescription, reqVO.getSeoDescription())
                .eqIfPresent(CmsContentDO::getProp1, reqVO.getProp1())
                .eqIfPresent(CmsContentDO::getProp2, reqVO.getProp2())
                .eqIfPresent(CmsContentDO::getProp3, reqVO.getProp3())
                .eqIfPresent(CmsContentDO::getProp4, reqVO.getProp4())
                .eqIfPresent(CmsContentDO::getImages, reqVO.getImages())
                .orderByDesc(CmsContentDO::getId));
    }

}