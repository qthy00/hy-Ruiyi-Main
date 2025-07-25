package cn.iocoder.yudao.module.swap.service.aftersale;

import cn.iocoder.yudao.module.swap.service.aftersale.bo.SwapAfterSaleLogCreateReqBO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.swap.controller.admin.aftersalelog.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersalelog.SwapAfterSaleLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * Swap售后订单日志 Service 接口
 *
 * @author Lilia
 */
public interface SwapAfterSaleLogService {

    /**
     * 创建Swap售后订单日志
     *
     * @param createReqVO 创建信息
     */
    void createAfterSaleLog(@Valid SwapAfterSaleLogCreateReqBO createReqVO);


    /**
     * 获得Swap售后订单日志分页
     *
     * @param pageReqVO 分页查询
     * @return Swap售后订单日志分页
     */
    PageResult<SwapAfterSaleLogDO> getAfterSaleLogPage(SwapAfterSaleLogPageReqVO pageReqVO);

}