package cn.iocoder.yudao.module.statistic.dal.mysql.mistakes;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo.CmsExamMistakesPageReqVO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.mistakes.CmsExamMistakesDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户错题记录 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsExamMistakesMapper extends BaseMapperX<CmsExamMistakesDO> {

    default PageResult<CmsExamMistakesDO> selectPage(CmsExamMistakesPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsExamMistakesDO>()
                .eqIfPresent(CmsExamMistakesDO::getUserId, reqVO.getUserId())
                .eqIfPresent(CmsExamMistakesDO::getQuestionId, reqVO.getQuestionId())
                .eqIfPresent(CmsExamMistakesDO::getMistakeCount, reqVO.getMistakeCount())
                .betweenIfPresent(CmsExamMistakesDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsExamMistakesDO::getId));
    }

    default CmsExamMistakesDO selectByUidAndQuestionId(Long userId, Long questionId){
        return selectOne(new LambdaQueryWrapperX<CmsExamMistakesDO>()
                        .eq(CmsExamMistakesDO::getUserId, userId)
                        .eq(CmsExamMistakesDO::getQuestionId, questionId));
    }
}