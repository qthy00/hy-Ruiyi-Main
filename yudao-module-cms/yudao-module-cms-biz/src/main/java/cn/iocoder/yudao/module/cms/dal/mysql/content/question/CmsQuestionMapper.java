package cn.iocoder.yudao.module.cms.dal.mysql.content.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterTotal;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsSectionTotal;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.CmsQuestionAIReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dto.SectionWithTotalDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.List;
import java.util.Map;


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
        MPJLambdaWrapper<CmsQuestionDO> query = new MPJLambdaWrapper<CmsQuestionDO>()
                .eqIfExists(CmsQuestionDO::getSiteId, reqVO.getSiteId())
                .eqIfExists(CmsQuestionDO::getType, reqVO.getType())
                .eqIfExists(CmsQuestionDO::getSourceType, reqVO.getSourceType())
                .likeIfExists(CmsQuestionDO::getContent, reqVO.getContent())
                .likeIfExists(CmsQuestionDO::getOptions, reqVO.getOptions())
                .likeIfExists(CmsQuestionDO::getAnalysis, reqVO.getAnalysis())
                .likeIfExists(CmsQuestionDO::getPoint, reqVO.getPoint())
                .likeIfExists(CmsQuestionDO::getAnswer, reqVO.getAnswer())
                .eqIfExists(CmsQuestionDO::getSubjected, reqVO.getSubjected())
                .groupBy(CmsQuestionDO::getContentId)
                .orderByDesc(CmsQuestionDO::getContentId);

        if(reqVO.getCategoryId() != null){
            query.innerJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsQuestionDO::getContentId)
                    .eq(CmsContentAssignDO::getCategoryId, reqVO.getCategoryId())
                    .eqIfExists(CmsContentAssignDO::getSubjectId, reqVO.getSubjectId())
                    .eqIfExists(CmsContentAssignDO::getChapterId, reqVO.getChapterId())
                    .eqIfExists(CmsContentAssignDO::getSectionId, reqVO.getSectionId());
        }
        return selectPage(reqVO, query);
    }


    @MapKey("chapterId")
    Map<Long, AppCmsChapterTotal> selectTotalCountByChapterIds(@Param("chapterIds") List<Long> chapterIds);


    @MapKey("sectionId")
    Map<Long, AppCmsSectionTotal> selectTotalCountBySectionIds(@Param("sectionIds") List<Long> sectionIds);


    IPage<Long> selectPagedContentIds(Page<Long> page, @Param("reqVO") CmsQuestionPageReqVO reqVO);

    void updateDuplicationStatus(@Param("ids") List<Long> ids, @Param("duplicated") int duplicated);


    List<SectionWithTotalDTO> selectSectionsWithTotalByChapterIds(@Param("chapterIds") List<Long> chapterIds);

    default CmsQuestionDO selectQuestionForAI(CmsQuestionAIReqVO reqVO) {
        MPJLambdaWrapperX<CmsQuestionDO> wrapper = new MPJLambdaWrapperX<CmsQuestionDO>()
                .selectAll(CmsQuestionDO.class)
                .leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsQuestionDO::getContentId)
                .eq(CmsQuestionDO::getAiHandle, false)
                .orderByDesc(CmsQuestionDO::getContentId)
                .last(" LIMIT 1");
        if(reqVO == null) {
            return selectOne(wrapper);
        }

        if(IdUtils.validate(reqVO.getCategoryId())) {
            wrapper.eq(CmsContentAssignDO::getCategoryId, reqVO.getCategoryId());
            wrapper.eq(CmsContentAssignDO::getSubjectId, 0L);
            wrapper.eq(CmsContentAssignDO::getChapterId, 0L);
            wrapper.eq(CmsContentAssignDO::getSectionId, 0L);
        }else if(IdUtils.validate(reqVO.getSubjectId())){
            wrapper.eq(CmsContentAssignDO::getSubjectId, reqVO.getSubjectId());
            wrapper.eq(CmsContentAssignDO::getChapterId, 0L);
            wrapper.eq(CmsContentAssignDO::getSectionId, 0L);
        }else if(IdUtils.validate(reqVO.getChapterId())){
            wrapper.eq(CmsContentAssignDO::getChapterId, reqVO.getChapterId());
            wrapper.eq(CmsContentAssignDO::getSectionId, 0L);
        }
        return selectOne(wrapper);
    }
}