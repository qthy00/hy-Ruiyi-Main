package cn.iocoder.yudao.module.cms.dal.mysql.feedback;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.feedback.CmsFeedbackDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.feedback.vo.*;

/**
 * 用户反馈 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsFeedbackMapper extends BaseMapperX<CmsFeedbackDO> {

    default PageResult<CmsFeedbackDO> selectPage(CmsFeedbackPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsFeedbackDO>()
                .eqIfPresent(CmsFeedbackDO::getUserId, reqVO.getUserId())
                .likeIfPresent(CmsFeedbackDO::getUserNickname, reqVO.getUserNickname())
                .eqIfPresent(CmsFeedbackDO::getAnonymous, reqVO.getAnonymous())
                .eqIfPresent(CmsFeedbackDO::getType, reqVO.getType())
                .eqIfPresent(CmsFeedbackDO::getDataId, reqVO.getDataId())
                .eqIfPresent(CmsFeedbackDO::getText, reqVO.getText())
                .betweenIfPresent(CmsFeedbackDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsFeedbackDO::getId));
    }

}