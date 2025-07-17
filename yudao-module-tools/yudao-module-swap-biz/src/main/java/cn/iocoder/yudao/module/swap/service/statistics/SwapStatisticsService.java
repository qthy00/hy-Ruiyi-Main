package cn.iocoder.yudao.module.swap.service.statistics;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.swap.controller.admin.statistics.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.statistics.SwapStatisticsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * Swap交易统计 Service 接口
 *
 * @author Lilia
 */
public interface SwapStatisticsService {

    /**
     * 创建Swap交易统计
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createStatistics(@Valid SwapStatisticsSaveReqVO createReqVO);

    /**
     * 更新Swap交易统计
     *
     * @param updateReqVO 更新信息
     */
    void updateStatistics(@Valid SwapStatisticsSaveReqVO updateReqVO);

    /**
     * 删除Swap交易统计
     *
     * @param id 编号
     */
    void deleteStatistics(Long id);

    /**
     * 获得Swap交易统计
     *
     * @param id 编号
     * @return Swap交易统计
     */
    SwapStatisticsDO getStatistics(Long id);

    /**
     * 获得Swap交易统计分页
     *
     * @param pageReqVO 分页查询
     * @return Swap交易统计分页
     */
    PageResult<SwapStatisticsDO> getStatisticsPage(SwapStatisticsPageReqVO pageReqVO);

}