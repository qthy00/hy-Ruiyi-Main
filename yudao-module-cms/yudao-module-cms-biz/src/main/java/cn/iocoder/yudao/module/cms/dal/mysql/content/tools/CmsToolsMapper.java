package cn.iocoder.yudao.module.cms.dal.mysql.content.tools;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;


/**
 * 工具模型 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsToolsMapper")
public interface CmsToolsMapper extends BaseMapperX<CmsToolsDO> {


    default PageResult<CmsToolsDO> selectPage(CmsToolsReqVO reqVO) {
        MPJLambdaWrapper<CmsToolsDO> query = new MPJLambdaWrapper<CmsToolsDO>()
                .selectAll(CmsToolsDO.class)
                .eqIfExists(CmsToolsDO::getSiteId, reqVO.getSiteId())
                .likeIfExists(CmsToolsDO::getName, reqVO.getName())
                .eqIfExists(CmsToolsDO::getSeries, reqVO.getSeries())
                .eqIfExists(CmsToolsDO::getAffiliateType, reqVO.getAffiliateType())
                .orderByDesc(CmsToolsDO::getAttributesCopy, CmsToolsDO::getSeries);

        query.leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsToolsDO::getContentId)
                .select(CmsContentAssignDO::getCategoryId, CmsContentAssignDO::getCategoryName);
        if(reqVO.getCategoryId() != null){
            query.eq(CmsContentAssignDO::getCategoryId, reqVO.getCategoryId());

        }
        return selectPage(reqVO, query);
    }
    
}