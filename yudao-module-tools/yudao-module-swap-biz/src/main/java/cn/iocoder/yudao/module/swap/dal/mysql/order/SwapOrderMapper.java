package cn.iocoder.yudao.module.swap.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderPageReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.utils.SwapUtil;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Swap交易订单 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapOrderMapper extends BaseMapperX<SwapOrderDO> {

    default PageResult<SwapOrderDO> selectPage(SwapOrderPageReqVO reqVO, Set<Long> userIds) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapOrderDO>()
                .eqIfPresent(SwapOrderDO::getNo, reqVO.getNo())
                .eqIfPresent(SwapOrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapOrderDO::getUserType, reqVO.getUserType())
                .eqIfPresent(SwapOrderDO::getStatus, reqVO.getStatus())
                .inIfPresent(SwapOrderDO::getType, reqVO.getTypes())
                .inIfPresent(SwapOrderDO::getUserId, userIds)
                .betweenIfPresent(SwapOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapOrderDO::getId));
    }

    default PageResult<SwapOrderDO> selectPageByUserId(AppSwapOrderPageReqVO reqVO) {
        LambdaQueryWrapperX<SwapOrderDO> wrapperX = new LambdaQueryWrapperX<SwapOrderDO>()
                .eqIfPresent(SwapOrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapOrderDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(SwapOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapOrderDO::getId);
        if (SwapUtil.isValidNoFormat(reqVO.getKeyword())) {
            wrapperX.eqIfPresent(SwapOrderDO::getNo, reqVO.getKeyword());
        } else {
            wrapperX.likeIfPresent(SwapOrderDO::getItemName, reqVO.getKeyword());
        }
        return selectPage(reqVO, wrapperX);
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
        SwapOrderDO orderDO = new SwapOrderDO()
                .setId(id)
                .setAfterSaleStatus(newAfterSaleStatus)
                .setAfterSaleId(afterSaleId);
        return updateById(orderDO);
    }
}