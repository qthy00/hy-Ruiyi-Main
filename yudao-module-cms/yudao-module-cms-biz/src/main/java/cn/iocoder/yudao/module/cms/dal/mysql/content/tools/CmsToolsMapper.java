package cn.iocoder.yudao.module.cms.dal.mysql.content.tools;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;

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
                .eqIfExists(CmsToolsDO::getSiteId, reqVO.getSiteId())
                .orderByDesc(CmsToolsDO::getSeries);

        if(reqVO.getCategoryId() != null){
            query.leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsToolsDO::getContentId)
                    .eq(CmsContentAssignDO::getCategoryId, reqVO.getCategoryId());
        }
        return selectPage(reqVO, query);
    }
    
}