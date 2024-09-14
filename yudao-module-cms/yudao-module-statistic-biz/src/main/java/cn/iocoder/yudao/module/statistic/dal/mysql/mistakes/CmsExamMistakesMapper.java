package cn.iocoder.yudao.module.statistic.dal.mysql.mistakes;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.statistic.dal.dataobject.mistakes.CmsExamMistakesDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo.*;

/**
 * 用户错题记录 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsExamMistakesMapper extends BaseMapperX<CmsExamMistakesDO> {

    default PageResult<CmsExamMistakesDO> selectPage(CmsExamMistakesPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsExamMistakesDO>()
                .eqIfPresent(CmsExamMistakesDO::getUid, reqVO.getUid())
                .eqIfPresent(CmsExamMistakesDO::getQuestionId, reqVO.getQuestionId())
                .eqIfPresent(CmsExamMistakesDO::getMistakeCount, reqVO.getMistakeCount())
                .betweenIfPresent(CmsExamMistakesDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsExamMistakesDO::getId));
    }

    default CmsExamMistakesDO selectByUidAndQuestionId(String uid, Long questionId){
        return selectOne(new LambdaQueryWrapperX<CmsExamMistakesDO>()
                        .eq(CmsExamMistakesDO::getUid, uid)
                        .eq(CmsExamMistakesDO::getQuestionId, questionId));
    }
}