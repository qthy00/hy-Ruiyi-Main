package cn.iocoder.yudao.module.cms.dal.mysql.paper;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.paper.vo.*;

/**
 * 试卷 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsExamPaperMapper extends BaseMapperX<CmsExamPaperDO> {

    default PageResult<CmsExamPaperDO> selectPage(CmsExamPaperPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsExamPaperDO>()
                .eqIfPresent(CmsExamPaperDO::getTitle, reqVO.getTitle())
                .eqIfPresent(CmsExamPaperDO::getDescription, reqVO.getDescription())
                .eqIfPresent(CmsExamPaperDO::getTotalScore, reqVO.getTotalScore())
                .eqIfPresent(CmsExamPaperDO::getTotalQuestions, reqVO.getTotalQuestions())
                .eqIfPresent(CmsExamPaperDO::getDurationMinutes, reqVO.getDurationMinutes())
                .eqIfPresent(CmsExamPaperDO::getDifficulty, reqVO.getDifficulty())
                .eqIfPresent(CmsExamPaperDO::getIsPublished, reqVO.getIsPublished())
                .eqIfPresent(CmsExamPaperDO::getUserId, reqVO.getUserId())
                .eqIfPresent(CmsExamPaperDO::getType, reqVO.getType())
                .eqIfPresent(CmsExamPaperDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CmsExamPaperDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsExamPaperDO::getId));
    }

}