package cn.iocoder.yudao.module.cms.dal.mysql.chapter;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.dal.dto.CmsChapterDTO;
import cn.iocoder.yudao.module.cms.dal.dto.CmsChapterStatDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 章节 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsChapterMapper extends BaseMapperX<CmsChapterDO> {

    default PageResult<CmsChapterDO> selectPage(CmsChapterPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsChapterDO>()
                .likeIfPresent(CmsChapterDO::getName, reqVO.getName())
                .eqIfPresent(CmsChapterDO::getSubjectId, reqVO.getSubjectId())
                .eqIfPresent(CmsChapterDO::getSiteId, reqVO.getSiteId())
                .betweenIfPresent(CmsChapterDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsChapterDO::getId));
    }


    default List<CmsChapterDO> selectListForTree() {
        return selectList(new LambdaQueryWrapperX<CmsChapterDO>()
                .orderByAsc(CmsChapterDO::getMyOrder, CmsChapterDO::getId));
    }

    default List<CmsChapterDO> selectListBySubjectId(Long subjectId){
        return selectList(new LambdaQueryWrapperX<CmsChapterDO>()
                .eqIfPresent(CmsChapterDO::getSubjectId, subjectId)
                .orderByAsc(CmsChapterDO::getMyOrder));
    }

    List<CmsChapterDTO> selectListWithTotalBySubjectId(@Param("subjectId") Long subjectId);

    List<CmsChapterStatDTO> statsByChapterIds(@Param("chapterIds") List<Long> chapterIds,
                                                @Param("userId") Long userId);
}