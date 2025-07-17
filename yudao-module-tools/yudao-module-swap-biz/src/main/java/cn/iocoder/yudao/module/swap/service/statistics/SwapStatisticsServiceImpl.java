package cn.iocoder.yudao.module.swap.service.statistics;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.swap.controller.admin.statistics.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.statistics.SwapStatisticsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.statistics.SwapStatisticsMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * Swap交易统计 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapStatisticsServiceImpl implements SwapStatisticsService {

    @Resource
    private SwapStatisticsMapper statisticsMapper;

    @Override
    public Long createStatistics(SwapStatisticsSaveReqVO createReqVO) {
        // 插入
        SwapStatisticsDO statistics = BeanUtils.toBean(createReqVO, SwapStatisticsDO.class);
        statisticsMapper.insert(statistics);
        // 返回
        return statistics.getId();
    }

    @Override
    public void updateStatistics(SwapStatisticsSaveReqVO updateReqVO) {
        // 校验存在
        validateStatisticsExists(updateReqVO.getId());
        // 更新
        SwapStatisticsDO updateObj = BeanUtils.toBean(updateReqVO, SwapStatisticsDO.class);
        statisticsMapper.updateById(updateObj);
    }

    @Override
    public void deleteStatistics(Long id) {
        // 校验存在
        validateStatisticsExists(id);
        // 删除
        statisticsMapper.deleteById(id);
    }

    private void validateStatisticsExists(Long id) {
        if (statisticsMapper.selectById(id) == null) {
            throw exception(STATISTICS_NOT_EXISTS);
        }
    }

    @Override
    public SwapStatisticsDO getStatistics(Long id) {
        return statisticsMapper.selectById(id);
    }

    @Override
    public PageResult<SwapStatisticsDO> getStatisticsPage(SwapStatisticsPageReqVO pageReqVO) {
        return statisticsMapper.selectPage(pageReqVO);
    }

}