package cn.iocoder.yudao.module.swap.dal.mysql.orderlog;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.dal.dataobject.orderlog.SwapOrderLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Swap交易订单日志 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapOrderLogMapper extends BaseMapperX<SwapOrderLogDO> {

    default List<SwapOrderLogDO> selectListByOrderId(Long orderId) {
        return selectList(new LambdaQueryWrapperX<SwapOrderLogDO>()
                .eq(SwapOrderLogDO::getOrderId, orderId)
                .orderByDesc(SwapOrderLogDO::getCreateTime));
    }
}