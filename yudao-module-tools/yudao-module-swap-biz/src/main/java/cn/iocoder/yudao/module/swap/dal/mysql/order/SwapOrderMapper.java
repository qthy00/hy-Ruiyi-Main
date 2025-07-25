package cn.iocoder.yudao.module.swap.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderPageReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.*;

import java.time.LocalDateTime;
import java.util.List;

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
                .eqIfPresent(SwapOrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapOrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(SwapOrderDO::getPayOrderId, reqVO.getPayOrderId())
                .eqIfPresent(SwapOrderDO::getPayStatus, reqVO.getPayStatus())
                .betweenIfPresent(SwapOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapOrderDO::getId));
    }

    default PageResult<SwapOrderDO> selectPageByUserId(AppSwapOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapOrderDO>()
                .eqIfPresent(SwapOrderDO::getNo, reqVO.getNo())
                .eqIfPresent(SwapOrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapOrderDO::getStatus, reqVO.getStatus())
                .inIfPresent(SwapOrderDO::getItemId, reqVO.getItemIds())
                .betweenIfPresent(SwapOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapOrderDO::getId));
    }

    default int updateByIdAndStatus(Long id, Integer status, SwapOrderDO swapOrderDO) {
        return update(swapOrderDO, new LambdaQueryWrapperX<SwapOrderDO>()
                .eq(SwapOrderDO::getId, id)
                .eq(SwapOrderDO::getStatus, status));
    }


    default SwapOrderDO selectOrderByIdAndUserId(Long id, Long userId){
        return selectOne(new LambdaQueryWrapperX<SwapOrderDO>()
                .eq(SwapOrderDO::getId, id)
                .eq(SwapOrderDO::getUserId, userId));
    }

    default List<SwapOrderDO> selectListByStatusAndCreateTimeLt(Integer status, LocalDateTime expireTime){
        return selectList(new LambdaQueryWrapperX<SwapOrderDO>()
                .eq(SwapOrderDO::getStatus, status)
                .lt(SwapOrderDO::getCreateTime, expireTime));
    }

    default int updateAfterSaleStatus(Long id, Integer oldAfterSaleStatus, Integer newAfterSaleStatus, Long afterSaleId){
        return update(new SwapOrderDO()
                        .setAfterSaleStatus(newAfterSaleStatus)
                        .setAfterSaleId(afterSaleId),
                new LambdaQueryWrapperX<SwapOrderDO>()
                        .eq(SwapOrderDO::getId, id)
                        .eq(SwapOrderDO::getAfterSaleStatus, oldAfterSaleStatus));
    }
}