package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppSimpleQuestionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-27 14:04
 **/
@Mapper
public interface CmsContentAssignMapper extends BaseMapperX<CmsContentAssignDO> {

    @Select("select category_id from cms_info_exam_assign where info_id = #{contentId}")
    List<Long> getCategoryIdsByContentId(@Param("contentId") Long contentId);

    @Update("UPDATE cms_info_exam_assign SET category_name = #{name} WHERE category_id = #{id}")
    void updateCatalogName(@Param("id") Long id, @Param("name") String name);

    @Update("UPDATE cms_info_exam_assign SET subject_name = #{name} WHERE subject_id = #{id}")
    void updateSubjectName(@Param("id") Long id, @Param("name") String name);

    @Update("UPDATE cms_info_exam_assign SET chapter_name = #{name} WHERE chapter_id = #{id}")
    void updateChapterName(@Param("id") Long id, @Param("name") String name);

    @Update("UPDATE cms_info_exam_assign SET section_name = #{name} WHERE section_id = #{id}")
    void updateSectionName(@Param("id") Long id, @Param("name") String name);

    @Delete("delete from cms_info_exam_assign where category_id = #{categoryId} and subject_id = #{subjectId}")
    void deleteByCateIdAndSubjectId(@Param("categoryId") Long categoryId, @Param("subjectId") Long subjectId);

    void deleteByContentIds(@Param("contentIds") List<Long> contentIds);

    List<Long> selectQuestionContentIds(@Param("reqVO") AppCmsQuestionReqVO reqVO, @Param("offset") Integer offset);

    List<Long> selectRandomQuestionContentIds(@Param("reqVO") AppCmsQuestionReqVO reqVO, @Param("offset") Integer offset);

    Long selectTotalQuestionContentIds(@Param("reqVO") AppCmsQuestionReqVO reqVO);

    List<Integer> getQuestionType(@Param("subjectId") Long subjectId);

    List<AppSimpleQuestionRespVO> selectSimpleQuestuons(@Param("limit") Integer limit, @Param("type") Integer type);

}
