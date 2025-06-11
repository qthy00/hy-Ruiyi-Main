package cn.iocoder.yudao.module.cms.dal.mysql.content.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsChapterTotal;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppCmsSectionTotal;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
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
                .orderByDesc(CmsQuestionDO::getContentId);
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

    @MapKey("chapterId")
    Map<Long, AppCmsChapterTotal> selectTotalCountByChapterIds(@Param("chapterIds") List<Long> chapterIds);


    @MapKey("sectionId")
    Map<Long, AppCmsSectionTotal> selectTotalCountBySectionIds(@Param("sectionIds") List<Long> sectionIds);

    @Select("SELECT * FROM `cms_models_question` WHERE parent_son_type IN (0, 1, 2) AND type = 8 AND `options` NOT LIKE '%\"A\":%' ")
    List<CmsQuestionDO> selectListByCustom();

    IPage<Long> selectPagedContentIds(Page<Long> page, @Param("reqVO") CmsQuestionPageReqVO reqVO);
}