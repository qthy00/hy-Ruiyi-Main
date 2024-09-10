package cn.iocoder.yudao.module.statistic.dal.mysql.statistic;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.statistic.dal.dataobject.statistic.CmsExamStatisticDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.statistic.controller.admin.statistic.vo.*;

/**
 * 用户答题统计 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsExamStatisticMapper extends BaseMapperX<CmsExamStatisticDO> {

    default PageResult<CmsExamStatisticDO> selectPage(CmsExamStatisticPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsExamStatisticDO>()
                .eqIfPresent(CmsExamStatisticDO::getUid, reqVO.getUid())
                .eqIfPresent(CmsExamStatisticDO::getTotalQuestions, reqVO.getTotalQuestions())
                .eqIfPresent(CmsExamStatisticDO::getCorrectQuestions, reqVO.getCorrectQuestions())
                .eqIfPresent(CmsExamStatisticDO::getAccuracy, reqVO.getAccuracy())
                .eqIfPresent(CmsExamStatisticDO::getAverageScore, reqVO.getAverageScore())
                .betweenIfPresent(CmsExamStatisticDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CmsExamStatisticDO::getId));
    }

}