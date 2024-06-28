package cn.iocoder.yudao.module.cms.dal.mysql.section;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.chapter.CmsChapterDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.section.vo.*;

import java.util.List;

/**
 * 章节下的小节 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsSectionMapper extends BaseMapperX<CmsSectionDO> {

    default PageResult<CmsSectionDO> selectPage(CmsSectionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsSectionDO>()
                .likeIfPresent(CmsSectionDO::getName, reqVO.getName())
                .eqIfPresent(CmsSectionDO::getChapterId, reqVO.getChapterId())
                .eqIfPresent(CmsSectionDO::getSiteId, reqVO.getSiteId())
                .betweenIfPresent(CmsSectionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsSectionDO::getId));
    }

    //default List<CmsSectionDO> selectList() {
    //    return selectList(new LambdaQueryWrapperX<CmsSectionDO>()
    //            .orderByDesc(CmsSectionDO::getId));
    //};
}