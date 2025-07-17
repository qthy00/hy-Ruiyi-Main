package cn.iocoder.yudao.module.swap.dal.mysql.order;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.*;

/**
 * Swap交易订单 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapOrderMapper extends BaseMapperX<SwapOrderDO> {

    default PageResult<SwapOrderDO> selectPage(SwapOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapOrderDO>()
                .eqIfPresent(SwapOrderDO::getNo, reqVO.getNo())
                .eqIfPresent(SwapOrderDO::getType, reqVO.getType())
                .eqIfPresent(SwapOrderDO::getTerminal, reqVO.getTerminal())
                .eqIfPresent(SwapOrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapOrderDO::getUserIp, reqVO.getUserIp())
                .eqIfPresent(SwapOrderDO::getUserRemark, reqVO.getUserRemark())
                .eqIfPresent(SwapOrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(SwapOrderDO::getCancelType, reqVO.getCancelType())
                .eqIfPresent(SwapOrderDO::getRemark, reqVO.getRemark())
                .eqIfPresent(SwapOrderDO::getPayOrderId, reqVO.getPayOrderId())
                .eqIfPresent(SwapOrderDO::getPayStatus, reqVO.getPayStatus())
                .betweenIfPresent(SwapOrderDO::getPayTime, reqVO.getPayTime())
                .eqIfPresent(SwapOrderDO::getPayChannelCode, reqVO.getPayChannelCode())
                .betweenIfPresent(SwapOrderDO::getFinishTime, reqVO.getFinishTime())
                .betweenIfPresent(SwapOrderDO::getCancelTime, reqVO.getCancelTime())
                .eqIfPresent(SwapOrderDO::getTotalPrice, reqVO.getTotalPrice())
                .eqIfPresent(SwapOrderDO::getDiscountPrice, reqVO.getDiscountPrice())
                .eqIfPresent(SwapOrderDO::getAdjustPrice, reqVO.getAdjustPrice())
                .eqIfPresent(SwapOrderDO::getPayPrice, reqVO.getPayPrice())
                .betweenIfPresent(SwapOrderDO::getDeliveryTime, reqVO.getDeliveryTime())
                .eqIfPresent(SwapOrderDO::getReceiverMobile, reqVO.getReceiverMobile())
                .eqIfPresent(SwapOrderDO::getRefundStatus, reqVO.getRefundStatus())
                .eqIfPresent(SwapOrderDO::getRefundPrice, reqVO.getRefundPrice())
                .eqIfPresent(SwapOrderDO::getUsePoint, reqVO.getUsePoint())
                .eqIfPresent(SwapOrderDO::getPointPrice, reqVO.getPointPrice())
                .eqIfPresent(SwapOrderDO::getGivePoint, reqVO.getGivePoint())
                .eqIfPresent(SwapOrderDO::getRefundPoint, reqVO.getRefundPoint())
                .eqIfPresent(SwapOrderDO::getVipPrice, reqVO.getVipPrice())
                .eqIfPresent(SwapOrderDO::getVirtual, reqVO.getVirtual())
                .betweenIfPresent(SwapOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapOrderDO::getId));
    }

    default int updateByIdAndStatus(Long id, Integer status, SwapOrderDO swapOrderDO) {
        return update(swapOrderDO, new LambdaQueryWrapperX<SwapOrderDO>()
                .eq(SwapOrderDO::getId, id)
                .eq(SwapOrderDO::getStatus, status));
    }
}