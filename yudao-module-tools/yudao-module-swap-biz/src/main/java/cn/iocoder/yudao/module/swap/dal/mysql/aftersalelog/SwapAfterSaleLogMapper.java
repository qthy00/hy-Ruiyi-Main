package cn.iocoder.yudao.module.swap.dal.mysql.aftersalelog;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersalelog.SwapAfterSaleLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.swap.controller.admin.aftersalelog.vo.*;

/**
 * Swap售后订单日志 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapAfterSaleLogMapper extends BaseMapperX<SwapAfterSaleLogDO> {

    default PageResult<SwapAfterSaleLogDO> selectPage(SwapAfterSaleLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapAfterSaleLogDO>()
                .eqIfPresent(SwapAfterSaleLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapAfterSaleLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(SwapAfterSaleLogDO::getAfterSaleId, reqVO.getAfterSaleId())
                .eqIfPresent(SwapAfterSaleLogDO::getBeforeStatus, reqVO.getBeforeStatus())
                .eqIfPresent(SwapAfterSaleLogDO::getAfterStatus, reqVO.getAfterStatus())
                .eqIfPresent(SwapAfterSaleLogDO::getOperateType, reqVO.getOperateType())
                .eqIfPresent(SwapAfterSaleLogDO::getContent, reqVO.getContent())
                .betweenIfPresent(SwapAfterSaleLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapAfterSaleLogDO::getId));
    }

}