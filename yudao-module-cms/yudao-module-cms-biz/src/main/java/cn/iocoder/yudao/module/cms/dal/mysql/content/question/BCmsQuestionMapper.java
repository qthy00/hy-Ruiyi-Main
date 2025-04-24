package cn.iocoder.yudao.module.cms.dal.mysql.content.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.BCmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;


/**
 * 考试类信息主表 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("bCmsQuestionMapper")
public interface BCmsQuestionMapper extends BaseMapperX<BCmsQuestionDO> {
    default PageResult<BCmsQuestionDO> selectPage(CmsQuestionPageReqVO reqVO) {
        MPJLambdaWrapperX<BCmsQuestionDO> query = new MPJLambdaWrapperX<BCmsQuestionDO>()
                .eqIfPresent(BCmsQuestionDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(BCmsQuestionDO::getType, reqVO.getType())
                .likeIfPresent(BCmsQuestionDO::getContent, reqVO.getContent())
                .orderByDesc(BCmsQuestionDO::getId);
        if(reqVO.getCategoryId() != null){
            query.leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsQuestionDO::getContentId)
                    .eqIfExists(CmsQuestionAssignDO::getCategoryId, reqVO.getCategoryId())
                    .groupBy(BCmsQuestionDO::getId);
        }
        return selectJoinPage(reqVO, BCmsQuestionDO.class, query);
    }
}