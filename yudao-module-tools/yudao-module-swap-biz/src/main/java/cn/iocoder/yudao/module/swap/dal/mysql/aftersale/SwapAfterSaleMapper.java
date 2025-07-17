package cn.iocoder.yudao.module.swap.dal.mysql.aftersale;

import java.util.*;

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
                .eqIfPresent(SwapAfterSaleDO::getWay, reqVO.getWay())
                .eqIfPresent(SwapAfterSaleDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapAfterSaleDO::getApplyReason, reqVO.getApplyReason())
                .eqIfPresent(SwapAfterSaleDO::getApplyDescription, reqVO.getApplyDescription())
                .eqIfPresent(SwapAfterSaleDO::getApplyPicUrls, reqVO.getApplyPicUrls())
                .eqIfPresent(SwapAfterSaleDO::getOrderId, reqVO.getOrderId())
                .eqIfPresent(SwapAfterSaleDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(SwapAfterSaleDO::getOrderItemId, reqVO.getOrderItemId())
                .eqIfPresent(SwapAfterSaleDO::getItemId, reqVO.getItemId())
                .likeIfPresent(SwapAfterSaleDO::getItemName, reqVO.getItemName())
                .betweenIfPresent(SwapAfterSaleDO::getAuditTime, reqVO.getAuditTime())
                .eqIfPresent(SwapAfterSaleDO::getAuditUserId, reqVO.getAuditUserId())
                .eqIfPresent(SwapAfterSaleDO::getAuditReason, reqVO.getAuditReason())
                .eqIfPresent(SwapAfterSaleDO::getRefundPrice, reqVO.getRefundPrice())
                .eqIfPresent(SwapAfterSaleDO::getPayRefundId, reqVO.getPayRefundId())
                .betweenIfPresent(SwapAfterSaleDO::getRefundTime, reqVO.getRefundTime())
                .betweenIfPresent(SwapAfterSaleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapAfterSaleDO::getId));
    }

}