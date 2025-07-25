package cn.iocoder.yudao.module.swap.dal.mysql.aftersale;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.*;

/**
 * 售后订单 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapAfterSaleMapper extends BaseMapperX<SwapAfterSaleDO> {

    default PageResult<SwapAfterSaleDO> selectPage(SwapAfterSalePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapAfterSaleDO>()
                .eqIfPresent(SwapAfterSaleDO::getNo, reqVO.getNo())
                .eqIfPresent(SwapAfterSaleDO::getType, reqVO.getType())
                .eqIfPresent(SwapAfterSaleDO::getStatus, reqVO.getStatus())
                .eqIfPresent(SwapAfterSaleDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapAfterSaleDO::getOrderNo, reqVO.getOrderNo())
                .likeIfPresent(SwapAfterSaleDO::getItemName, reqVO.getItemName())
                .betweenIfPresent(SwapAfterSaleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapAfterSaleDO::getId));
    }

    default PageResult<SwapAfterSaleDO> selectPage(Long userId, PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<SwapAfterSaleDO>()
                .eqIfPresent(SwapAfterSaleDO::getUserId, userId)
                .orderByDesc(SwapAfterSaleDO::getId));
    }

    default SwapAfterSaleDO selectByIdAndUserId(Long id, Long userId){
        return selectOne(SwapAfterSaleDO::getId, id,
                SwapAfterSaleDO::getUserId, userId);
    }

    default int updateByIdAndStatus(Long id, Integer status, SwapAfterSaleDO updateObj){
        return update(updateObj, new LambdaQueryWrapperX<SwapAfterSaleDO>()
                .eq(SwapAfterSaleDO::getId, id)
                .eq(SwapAfterSaleDO::getStatus, status));
    }
}