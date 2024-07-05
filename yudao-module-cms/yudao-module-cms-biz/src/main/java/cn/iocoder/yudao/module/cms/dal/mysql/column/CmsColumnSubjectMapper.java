package cn.iocoder.yudao.module.cms.dal.mysql.column;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnSubjectDO;
import org.apache.ibatis.annotations.*;

import java.util.List;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:05
 **/

/**
 * 科目 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsColumnSubjectMapper extends BaseMapperX<CmsColumnSubjectDO> {

    void createColumnSubjectAssociation(Long subjectId, Long categoryId);
    //void deleteAssociationBySubjectId(Long subjectId);

    //void deleteAssociationByCateId(Long categoryId);

    @Select("SELECT * FROM `cms_column_cate_subject` WHERE `subject_id` = ${tagId}")
    List<CmsColumnSubjectDO> selectByTagId(@Param("tagId") Long tagId);

    @Select("SELECT * FROM `cms_column_cate_subject` WHERE `category_id` = ${columnId} AND `subject_id` = ${tagId} LIMIT 1")
    CmsColumnSubjectDO selectOne (@Param("columnId") Long columnId, @Param("tagId") Long tagId);

    @Delete("DELETE FROM `cms_column_cate_subject` WHERE `category_id` = ${columnId}")
    void deleteAssociationByCateId(@Param("columnId") Long columnId);

    @Delete("DELETE FROM `cms_column_cate_subject` WHERE `subject_id` = ${subjectId}")
    void deleteAssociationBySubjectId(@Param("columnId") Long subjectId);
}