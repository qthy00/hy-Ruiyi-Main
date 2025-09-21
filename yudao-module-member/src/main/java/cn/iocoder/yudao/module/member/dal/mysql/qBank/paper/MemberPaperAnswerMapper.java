package cn.iocoder.yudao.module.member.dal.mysql.qBank.paper;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.controller.admin.qBank.paper.vo.MemberPaperAnswerPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.paper.MemberPaperAnswerDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户试卷答题 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface MemberPaperAnswerMapper extends BaseMapperX<MemberPaperAnswerDO> {

    default PageResult<MemberPaperAnswerDO> selectPage(MemberPaperAnswerPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberPaperAnswerDO>()
                .eqIfPresent(MemberPaperAnswerDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MemberPaperAnswerDO::getPaperId, reqVO.getPaperId())
                .eqIfPresent(MemberPaperAnswerDO::getQuestionId, reqVO.getQuestionId())
                .eqIfPresent(MemberPaperAnswerDO::getUserAnswer, reqVO.getUserAnswer())
                .eqIfPresent(MemberPaperAnswerDO::getIsCorrect, reqVO.getIsCorrect())
                .eqIfPresent(MemberPaperAnswerDO::getScore, reqVO.getScore())
                .betweenIfPresent(MemberPaperAnswerDO::getSpendTime, reqVO.getSpendTime())
                .betweenIfPresent(MemberPaperAnswerDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MemberPaperAnswerDO::getId));
    }

}