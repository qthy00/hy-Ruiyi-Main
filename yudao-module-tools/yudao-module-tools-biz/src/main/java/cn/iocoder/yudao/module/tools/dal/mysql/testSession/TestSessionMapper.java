package cn.iocoder.yudao.module.tools.dal.mysql.testSession;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.tools.dal.dataobject.testSession.TestSessionDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.tools.controller.admin.testSession.vo.*;

/**
 * 测试记录 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface TestSessionMapper extends BaseMapperX<TestSessionDO> {

    default PageResult<TestSessionDO> selectPage(TestSessionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TestSessionDO>()
                .eqIfPresent(TestSessionDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(TestSessionDO::getUserId, reqVO.getUserId())
                .eqIfPresent(TestSessionDO::getDimensionScores, reqVO.getDimensionScores())
                .eqIfPresent(TestSessionDO::getAnswers, reqVO.getAnswers())
                .eqIfPresent(TestSessionDO::getResultSummary, reqVO.getResultSummary())
                .eqIfPresent(TestSessionDO::getRecommendation, reqVO.getRecommendation())
                .betweenIfPresent(TestSessionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TestSessionDO::getId));
    }

}