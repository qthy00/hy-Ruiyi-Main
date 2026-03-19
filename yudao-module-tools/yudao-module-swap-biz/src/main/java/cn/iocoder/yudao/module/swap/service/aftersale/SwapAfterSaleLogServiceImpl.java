package cn.iocoder.yudao.module.swap.service.aftersale;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.swap.service.aftersale.bo.SwapAfterSaleLogCreateReqBO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.controller.admin.aftersalelog.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersalelog.SwapAfterSaleLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import cn.iocoder.yudao.module.swap.dal.mysql.aftersalelog.SwapAfterSaleLogMapper;

import java.util.List;

/**
 * Swap售后订单日志 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapAfterSaleLogServiceImpl implements SwapAfterSaleLogService {

    @Resource
    private SwapAfterSaleLogMapper swapAfterSaleLogMapper;


    @Override
    public void createAfterSaleLog(SwapAfterSaleLogCreateReqBO createReqVO) {
        SwapAfterSaleLogDO afterSaleLog = BeanUtils.toBean(createReqVO, SwapAfterSaleLogDO.class);
        swapAfterSaleLogMapper.insert(afterSaleLog);
    }

    @Override
    public List<SwapAfterSaleLogDO> getAfterSaleLogList(Long afterSaleId) {
        return swapAfterSaleLogMapper.selectListByAfterSaleId(afterSaleId);
    }


}