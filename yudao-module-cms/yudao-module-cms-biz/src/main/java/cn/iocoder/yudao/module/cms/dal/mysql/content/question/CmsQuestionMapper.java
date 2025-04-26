package cn.iocoder.yudao.module.cms.dal.mysql.content.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.List;


/**
 * 考试类信息主表 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("cmsQuestionMapper")
public interface CmsQuestionMapper extends BaseMapperX<CmsQuestionDO> {

    List<CmsClassificationsReqVO> getClassifications(@Param("contentId") Long contentId);

    default PageResult<CmsQuestionDO> selectPage(CmsQuestionPageReqVO reqVO) {
        MPJLambdaWrapperX<CmsQuestionDO> query = new MPJLambdaWrapperX<CmsQuestionDO>()
                .eqIfPresent(CmsQuestionDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(CmsQuestionDO::getType, reqVO.getType())
                .eqIfPresent(CmsQuestionDO::getSourceType, reqVO.getSourceType())
                .likeIfPresent(CmsQuestionDO::getContent, reqVO.getContent())
                .likeIfPresent(CmsQuestionDO::getOptions, reqVO.getOptions())
                .likeIfPresent(CmsQuestionDO::getAnalysis, reqVO.getAnalysis())
                .likeIfPresent(CmsQuestionDO::getPoint, reqVO.getPoint())
                .likeIfPresent(CmsQuestionDO::getAnswer, reqVO.getAnswer())
                .eqIfPresent(CmsQuestionDO::getSubjected, reqVO.getSubjected())
                .orderByDesc(CmsQuestionDO::getContent);
        query.groupBy(CmsQuestionDO::getContentId);
        if(reqVO.getCategoryId() != null){
            query.leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsQuestionDO::getContentId)
                    .eqIfExists(CmsQuestionAssignDO::getCategoryId, reqVO.getCategoryId())
                    .eqIfExists(CmsQuestionAssignDO::getSubjectId, reqVO.getSubjectId())
                    .eqIfExists(CmsQuestionAssignDO::getChapterId, reqVO.getChapterId())
                    .eqIfExists(CmsQuestionAssignDO::getSectionId, reqVO.getSectionId());
        }
        return selectJoinPage(reqVO, CmsQuestionDO.class, query);
    }


    //default List<CmsQuestionDO> slectList(CmsQuestionPageReqVO reqVO) {
    //    MPJLambdaWrapperX<CmsQuestionDO> query = new MPJLambdaWrapperX<CmsQuestionDO>()
    //            .eqIfPresent(CmsQuestionDO::getSiteId, reqVO.getSiteId())
    //            .eqIfPresent(CmsQuestionDO::getType, reqVO.getType())
    //            .eqIfPresent(CmsQuestionDO::getSourceType, reqVO.getSourceType())
    //            .likeIfPresent(CmsQuestionDO::getContent, reqVO.getContent())
    //            .likeIfPresent(CmsQuestionDO::getOptions, reqVO.getOptions())
    //            .likeIfPresent(CmsQuestionDO::getAnalysis, reqVO.getAnalysis())
    //            .likeIfPresent(CmsQuestionDO::getPoint, reqVO.getPoint())
    //            .likeIfPresent(CmsQuestionDO::getAnswer, reqVO.getAnswer())
    //            .eqIfPresent(CmsQuestionDO::getSubjected, reqVO.getSubjected())
    //            .orderByDesc(CmsQuestionDO::getId);
    //    query.groupBy(CmsQuestionDO::getContentId);
    //    if(reqVO.getCategoryId() != null){
    //        query.leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsQuestionDO::getContentId)
    //                .eqIfExists(CmsQuestionAssignDO::getCategoryId, reqVO.getCategoryId())
    //                .eqIfExists(CmsQuestionAssignDO::getSubjectId, reqVO.getSubjectId())
    //                .eqIfExists(CmsQuestionAssignDO::getChapterId, reqVO.getChapterId())
    //                .eqIfExists(CmsQuestionAssignDO::getSectionId, reqVO.getSectionId())
    //                .groupBy(CmsQuestionDO::getId);
    //    }
    //
    //    return selectJoinList(CmsQuestionDO.class, query);
    //}
}