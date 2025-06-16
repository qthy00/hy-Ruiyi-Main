package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 17:29
 **/
@Primary
@Mapper
@Component("bCmsContentMapper")
public interface BCmsContentMapper extends BaseMapperX<BCmsContent> {

    default PageResult<BCmsContent> selectPage(CmsContentPageReqVO reqVO) {
        MPJLambdaWrapperX<BCmsContent> wrapper = new MPJLambdaWrapperX<BCmsContent>()
                .eqIfPresent(BCmsContent::getSiteId, reqVO.getSiteId())
                .eqIfPresent(BCmsContent::getContentType, reqVO.getContentType())
                .likeIfPresent(BCmsContent::getTitle, reqVO.getTitle())
                .orderByDesc(BCmsContent::getId);

        if(reqVO.getCatalogId() != null){
            wrapper.leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId)
                    .eq(CmsContentAssignDO::getCategoryId, reqVO.getCatalogId());
        }

        return selectPage(reqVO, wrapper);
    }
}
