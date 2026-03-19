package cn.iocoder.yudao.module.swap.dal.mysql.statistics;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.dal.dataobject.statistics.SwapStatisticsDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.swap.controller.admin.statistics.vo.*;

/**
 * Swap交易统计 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapStatisticsMapper extends BaseMapperX<SwapStatisticsDO> {

    default PageResult<SwapStatisticsDO> selectPage(SwapStatisticsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapStatisticsDO>()
                .betweenIfPresent(SwapStatisticsDO::getTime, reqVO.getTime())
                .eqIfPresent(SwapStatisticsDO::getOrderCreateCount, reqVO.getOrderCreateCount())
                .eqIfPresent(SwapStatisticsDO::getOrderPayPrice, reqVO.getOrderPayPrice())
                .eqIfPresent(SwapStatisticsDO::getAfterSaleCount, reqVO.getAfterSaleCount())
                .eqIfPresent(SwapStatisticsDO::getAfterSaleRefundPrice, reqVO.getAfterSaleRefundPrice())
                .eqIfPresent(SwapStatisticsDO::getWalletPayPrice, reqVO.getWalletPayPrice())
                .eqIfPresent(SwapStatisticsDO::getRechargePayCount, reqVO.getRechargePayCount())
                .eqIfPresent(SwapStatisticsDO::getRechargePayPrice, reqVO.getRechargePayPrice())
                .eqIfPresent(SwapStatisticsDO::getRechargeRefundCount, reqVO.getRechargeRefundCount())
                .eqIfPresent(SwapStatisticsDO::getRechargeRefundPrice, reqVO.getRechargeRefundPrice())
                .betweenIfPresent(SwapStatisticsDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapStatisticsDO::getId));
    }

}