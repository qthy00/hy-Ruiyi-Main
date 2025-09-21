package cn.iocoder.yudao.module.member.dal.mysql.qBank.mistakes;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.mistakes.CmsExamMistakesDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户错题记录 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsExamMistakesMapper extends BaseMapperX<CmsExamMistakesDO> {


    default CmsExamMistakesDO selectByUidAndQuestionId(Long userId, Long questionId){
        return selectOne(new LambdaQueryWrapperX<CmsExamMistakesDO>()
                        .eq(CmsExamMistakesDO::getUserId, userId)
                        .eq(CmsExamMistakesDO::getQuestionId, questionId));
    }
}