package cn.iocoder.yudao.module.cms.dal.mysql.section;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.app.chapter.vo.AppMistakeChapterReqVO;
import cn.iocoder.yudao.module.cms.controller.app.section.vo.AppCmsSectionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 章节下的小节 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsSectionMapper extends BaseMapperX<CmsSectionDO> {

    default PageResult<CmsSectionDO> selectPage(CmsSectionReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsSectionDO>()
                .likeIfPresent(CmsSectionDO::getName, reqVO.getName())
                .eqIfPresent(CmsSectionDO::getChapterId, reqVO.getChapterId())
                .eqIfPresent(CmsSectionDO::getSiteId, reqVO.getSiteId())
                .betweenIfPresent(CmsSectionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsSectionDO::getId));
    }

    default List<CmsSectionDO> selectListForTree() {
        return selectList(new LambdaQueryWrapperX<CmsSectionDO>()
                .orderByAsc(CmsSectionDO::getMyOrder, CmsSectionDO::getId));
    };

    List<AppCmsSectionRespVO> getMistakesSectionList(@Param("reqVO") AppMistakeChapterReqVO reqVO);

    List<CmsSectionDO> selectListByChapterIds(@Param("chapterIds") List<Long> chapterIds);

    List<AppCmsSectionRespVO> selectListWithTotalByChapterIds(List<Long> chapterIds);

    @MapKey("chapterId")
    List<Map<String, Object>> selectSectionCountByChapterIds(List<Long> chapterIds);
}