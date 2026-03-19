package cn.iocoder.yudao.module.swap.dal.mysql.aftersalelog;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersalelog.SwapAfterSaleLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Swap售后订单日志 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapAfterSaleLogMapper extends BaseMapperX<SwapAfterSaleLogDO> {


    default List<SwapAfterSaleLogDO> selectListByAfterSaleId(Long afterSaleId){
        return selectList(new LambdaQueryWrapperX<SwapAfterSaleLogDO>()
                .eq(SwapAfterSaleLogDO::getAfterSaleId, afterSaleId)
                .orderByDesc(SwapAfterSaleLogDO::getCreateTime));
    }
}