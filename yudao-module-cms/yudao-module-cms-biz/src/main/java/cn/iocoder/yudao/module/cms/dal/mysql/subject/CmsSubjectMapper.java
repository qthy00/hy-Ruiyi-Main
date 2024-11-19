package cn.iocoder.yudao.module.cms.dal.mysql.subject;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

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
public interface CmsSubjectMapper extends BaseMapperX<CmsSubjectDO> {

    default List<CmsSubjectDO> selectList(CmsSubjectReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<CmsSubjectDO>()
                .likeIfPresent(CmsSubjectDO::getName, reqVO.getName())
                .eqIfPresent(CmsSubjectDO::getIsDefault, reqVO.getIsDefault())
                .eqIfPresent(CmsSubjectDO::getSiteId, reqVO.getSiteId())
                .orderByDesc(CmsSubjectDO::getMyOrder));
    }

    List<CmsSubjectRespVO> getSubjectsByCateId(@Param("categoryId") Long categoryId);

    List<CmsSubjectListVO> selectListWithCateInfo(@Param("siteId") Long siteId);


    List<CmsSubjectTreeVO> selectAssociatedCate(@Param("id") Long id);

    @Select("SELECT id, `name`, deleted FROM cms_column_subject WHERE `name` = #{subjectName}  AND site_id = #{siteId}")
    CmsSubjectDO validateNameExists(@Param("subjectName") String subjectName, @Param("siteId") Long siteId);

    @Update("UPDATE cms_column_subject SET deleted = 0 WHERE id = #{id}")
    void recycleSubject(@Param("id") Long id);
}