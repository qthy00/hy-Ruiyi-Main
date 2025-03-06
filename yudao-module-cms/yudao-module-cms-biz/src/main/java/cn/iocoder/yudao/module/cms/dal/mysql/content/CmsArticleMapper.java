package cn.iocoder.yudao.module.cms.dal.mysql.content;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsArticleDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 文章详情 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsAudioMapper")
public interface CmsArticleMapper extends BaseMapperX<CmsArticleDO> {

    default PageResult<CmsArticleDO> selectPage(CmsArticlePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsArticleDO>()
                .eqIfPresent(CmsArticleDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsArticleDO::getContentHtml, reqVO.getContentHtml())
                .eqIfPresent(CmsArticleDO::getPageTitles, reqVO.getPageTitles())
                .eqIfPresent(CmsArticleDO::getDownloadRemoteImage, reqVO.getDownloadRemoteImage())
                .eqIfPresent(CmsArticleDO::getFormat, reqVO.getFormat())
                .orderByDesc(CmsArticleDO::getContentId));
    }

}