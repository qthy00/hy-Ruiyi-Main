package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-27 14:04
 **/
@Mapper
public interface CmsContentAssignMapper extends BaseMapperX<CmsContentAssignDO> {

    @Delete("delete from cms_info_exam_assign where category_id = #{categoryId} and subject_id = #{subjectId}")
    void deleteByCateIdAndSubjectId(@Param("categoryId") Long categoryId, @Param("subjectId") Long subjectId);

    default List<CmsContentAssignDO> selectLists(Long categoryId, Long subjectId, Long chapterId, Long sectionId) {
        return selectList(new LambdaQueryWrapperX<CmsContentAssignDO>()
                .eqIfPresent(CmsContentAssignDO::getCategoryId, categoryId)
                .eqIfPresent(CmsContentAssignDO::getSubjectId, subjectId)
                .eqIfPresent(CmsContentAssignDO::getChapterId, chapterId)
                .eqIfPresent(CmsContentAssignDO::getSectionId, sectionId));
    }

    @Select("select category_id from cms_info_exam_assign where info_id = #{contentId}")
    List<Long> getCategoryIdsByContentId(@Param("contentId") Long contentId);

    void deleteByContentIds(@Param("contentIds") List<Long> contentIds);
}
