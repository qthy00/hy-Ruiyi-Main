package cn.iocoder.yudao.module.swap.service.order;

import cn.iocoder.yudao.module.swap.service.order.bo.SwapOrderLogCreateReqBO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import cn.iocoder.yudao.module.swap.dal.dataobject.orderlog.SwapOrderLogDO;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.orderlog.SwapOrderLogMapper;

/**
 * Swap交易订单日志 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapOrderLogServiceImpl implements SwapOrderLogService {

    @Resource
    private SwapOrderLogMapper orderLogMapper;

    @Override
    public void createOrderLog(SwapOrderLogCreateReqBO createReqVO) {
        if(createReqVO == null) {
            return;
        }
        SwapOrderLogDO createBO = BeanUtils.toBean(createReqVO, SwapOrderLogDO.class);

        orderLogMapper.insert(createBO);
    }

    @Override
    public List<SwapOrderLogDO> getOrderLogListByOrderId(Long orderId) {
        return orderLogMapper.selectListByOrderId(orderId);
    }



}