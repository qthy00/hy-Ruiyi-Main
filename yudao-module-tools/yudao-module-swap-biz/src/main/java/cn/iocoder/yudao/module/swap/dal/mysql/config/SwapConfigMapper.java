package cn.iocoder.yudao.module.swap.dal.mysql.config;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.swap.controller.admin.config.vo.*;

/**
 * 交易中心配置 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapConfigMapper extends BaseMapperX<SwapConfigDO> {

    default PageResult<SwapConfigDO> selectPage(SwapConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapConfigDO>()
                .eqIfPresent(SwapConfigDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(SwapConfigDO::getBrokerageEnabled, reqVO.getBrokerageEnabled())
                .eqIfPresent(SwapConfigDO::getBrokerageEnabledCondition, reqVO.getBrokerageEnabledCondition())
                .eqIfPresent(SwapConfigDO::getBrokerageBindMode, reqVO.getBrokerageBindMode())
                .eqIfPresent(SwapConfigDO::getBrokeragePosterUrls, reqVO.getBrokeragePosterUrls())
                .eqIfPresent(SwapConfigDO::getBrokerageFirstPercent, reqVO.getBrokerageFirstPercent())
                .eqIfPresent(SwapConfigDO::getBrokerageSecondPercent, reqVO.getBrokerageSecondPercent())
                .eqIfPresent(SwapConfigDO::getBrokerageWithdrawMinPrice, reqVO.getBrokerageWithdrawMinPrice())
                .eqIfPresent(SwapConfigDO::getBrokerageWithdrawFeePercent, reqVO.getBrokerageWithdrawFeePercent())
                .eqIfPresent(SwapConfigDO::getBrokerageFrozenDays, reqVO.getBrokerageFrozenDays())
                .eqIfPresent(SwapConfigDO::getBrokerageWithdrawTypes, reqVO.getBrokerageWithdrawTypes())
                .betweenIfPresent(SwapConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapConfigDO::getId));
    }

}