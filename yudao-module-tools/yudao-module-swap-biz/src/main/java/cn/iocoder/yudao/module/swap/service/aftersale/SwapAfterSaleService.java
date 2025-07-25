package cn.iocoder.yudao.module.swap.service.aftersale;

import java.util.*;

import cn.iocoder.yudao.module.swap.controller.app.aftersale.vo.AppSwapAfterSaleCreateReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 售后订单 Service 接口
 *
 * @author Lilia
 */
public interface SwapAfterSaleService {

    /**
     * 创建售后订单
     *
     * @param userId 用户ID
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createAfterSale(Long userId, @Valid AppSwapAfterSaleCreateReqVO createReqVO);

    /**
     * 更新售后订单
     *
     * @param updateReqVO 更新信息
     */
    void updateAfterSale(@Valid SwapAfterSaleSaveReqVO updateReqVO);

    /**
     * 删除售后订单
     *
     * @param id 编号
     */
    void deleteAfterSale(Long id);

    /**
     * 获得售后订单
     * @param id 编号
     * @return 售后订单
     */
    SwapAfterSaleDO getAfterSale(Long id);
    SwapAfterSaleDO getAfterSale(Long userId, Long id);
    SwapAfterSaleDO getAfterSaleByOrderId(Long id);
    /**
     * 获得售后订单分页
     *
     * @param pageReqVO 分页查询
     * @return 售后订单分页
     */
    PageResult<SwapAfterSaleDO> getAfterSalePage(SwapAfterSalePageReqVO pageReqVO);

    /**
     * 【会员】获得售后订单分页
     *
     * @param userId    用户编号
     * @param pageParam 分页参数
     * @return 售后订单分页
     */
    PageResult<SwapAfterSaleDO> getAfterSalePage(Long userId, PageParam pageParam);

    /**
     * 【会员】取消售后
     *
     * @param userId 会员用户编号
     * @param id     售后编号
     */
    void cancelAfterSale(Long userId, Long id);
}