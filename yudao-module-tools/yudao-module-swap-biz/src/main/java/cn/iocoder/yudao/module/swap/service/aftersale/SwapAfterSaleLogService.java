package cn.iocoder.yudao.module.swap.service.aftersale;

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
     * @return 编号
     */
    Long createAfterSaleLog(@Valid SwapAfterSaleLogSaveReqVO createReqVO);

    /**
     * 更新Swap售后订单日志
     *
     * @param updateReqVO 更新信息
     */
    void updateAfterSaleLog(@Valid SwapAfterSaleLogSaveReqVO updateReqVO);

    /**
     * 删除Swap售后订单日志
     *
     * @param id 编号
     */
    void deleteAfterSaleLog(Long id);

    /**
     * 获得Swap售后订单日志
     *
     * @param id 编号
     * @return Swap售后订单日志
     */
    SwapAfterSaleLogDO getAfterSaleLog(Long id);

    /**
     * 获得Swap售后订单日志分页
     *
     * @param pageReqVO 分页查询
     * @return Swap售后订单日志分页
     */
    PageResult<SwapAfterSaleLogDO> getAfterSaleLogPage(SwapAfterSaleLogPageReqVO pageReqVO);

}