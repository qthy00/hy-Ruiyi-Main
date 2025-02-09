package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-27 14:04
 **/
@Mapper
public interface CmsQuestionAssignMapper extends BaseMapperX<CmsQuestionAssignDO> {

    @Delete("delete from cms_info_exam_assign where category_id = #{categoryId} and subject_id = #{subjectId}")
    void deleteByCateIdAndSubjectId(@Param("categoryId") Long categoryId, @Param("subjectId") Long subjectId);

    default List<CmsQuestionAssignDO> selectLists(Long categoryId, Long subjectId, Long chapterId, Long sectionId) {
        return selectList(new LambdaQueryWrapperX<CmsQuestionAssignDO>()
                .eqIfPresent(CmsQuestionAssignDO::getCategoryId, categoryId)
                .eqIfPresent(CmsQuestionAssignDO::getSubjectId, subjectId)
                .eqIfPresent(CmsQuestionAssignDO::getChapterId, chapterId)
                .eqIfPresent(CmsQuestionAssignDO::getSectionId, sectionId));
    }

    @Update("UPDATE cms_info_exam_assign " +
            "SET subject_id = 0, subject_name = '', chapter_id = 0, chapter_name = '', section_id = 0, section_name = '' " +
            "WHERE category_id = #{categoryId} AND subject_id = #{subjectId}")
    void updateByCateIdAndSubId(@Param("categoryId") Long categoryId, @Param("subjectId") Long subjectId);

    default List<CmsQuestionAssignDO> getInfoByIds(List<Long> subjectIds, List<Long> chapterIds, List<Long> sectionIds, List<Long> infoIds) {
        return selectList(new LambdaQueryWrapperX<CmsQuestionAssignDO>()
                .inIfPresent(CmsQuestionAssignDO::getInfoId, infoIds)
                .inIfPresent(CmsQuestionAssignDO::getSubjectId, subjectIds)
                .inIfPresent(CmsQuestionAssignDO::getChapterId, chapterIds)
                .inIfPresent(CmsQuestionAssignDO::getSectionId, sectionIds)
                .orderByAsc(CmsQuestionAssignDO::getInfoId));
    }



}
