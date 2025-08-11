package cn.iocoder.yudao.module.member.dal.mysql.question;


import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.question.FaqQuestionDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.question.vo.*;

/**
 * 用户问题反馈 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface FaqQuestionMapper extends BaseMapperX<FaqQuestionDO> {

    default PageResult<FaqQuestionDO> selectPage(FaqQuestionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FaqQuestionDO>()
                .eqIfPresent(FaqQuestionDO::getUserId, reqVO.getUserId())
                .eqIfPresent(FaqQuestionDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(FaqQuestionDO::getQuestion, reqVO.getQuestion())
                .eqIfPresent(FaqQuestionDO::getCategory, reqVO.getCategory())
                .eqIfPresent(FaqQuestionDO::getStatus, reqVO.getStatus())
                .orderByDesc(FaqQuestionDO::getId));
    }

}