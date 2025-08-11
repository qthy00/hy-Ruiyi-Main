package cn.iocoder.yudao.module.swap.dal.mysql.affiliate;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawPageReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateWithdrawDO;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateWithdrawSummaryRespBO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 佣金提现 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapAffiliateWithdrawMapper extends BaseMapperX<SwapAffiliateWithdrawDO> {

    default PageResult<SwapAffiliateWithdrawDO> selectPage(SwapAffiliateWithdrawPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapAffiliateWithdrawDO>()
                .eqIfPresent(SwapAffiliateWithdrawDO::getUserId, reqVO.getUserId())
                .eqIfPresent(SwapAffiliateWithdrawDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(SwapAffiliateWithdrawDO::getType, reqVO.getType())
                .likeIfPresent(SwapAffiliateWithdrawDO::getUserName, reqVO.getUserName())
                .eqIfPresent(SwapAffiliateWithdrawDO::getUserAccount, reqVO.getUserAccount())
                .likeIfPresent(SwapAffiliateWithdrawDO::getBankName, reqVO.getBankName())
                .eqIfPresent(SwapAffiliateWithdrawDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(SwapAffiliateWithdrawDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SwapAffiliateWithdrawDO::getId));
    }

    default List<AffiliateWithdrawSummaryRespBO> selectCountAndSumPriceByUserIdAndStatus(Set<Long> userIds, Set<Integer> status){
        List<Map<String, Object>> list = selectMaps(new MPJLambdaWrapper<SwapAffiliateWithdrawDO>()
                .select(SwapAffiliateWithdrawDO::getUserId)
                .selectCount(SwapAffiliateWithdrawDO::getId, AffiliateWithdrawSummaryRespBO::getCount)
                .selectSum(SwapAffiliateWithdrawDO::getPrice)
                .in(SwapAffiliateWithdrawDO::getUserId, userIds)
                .in(SwapAffiliateWithdrawDO::getStatus, status)
                .groupBy(SwapAffiliateWithdrawDO::getUserId));
        return BeanUtil.copyToList(list, AffiliateWithdrawSummaryRespBO.class);
    }

    default int updateByIdAndStatus(Long id, Integer status, SwapAffiliateWithdrawDO updateObj){
        return update(updateObj, new LambdaUpdateWrapper<SwapAffiliateWithdrawDO>()
                .eq(SwapAffiliateWithdrawDO::getId, id)
                .eq(SwapAffiliateWithdrawDO::getStatus, status));

    }

    default Long getMonthWithdrawCountByUserId(Long userId, Long siteId,  Set<Integer> status){
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentMonthFirstDay = now.with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime currentMonthBegin = LocalDateTimeUtil.beginOfDay(currentMonthFirstDay);

        return selectCount(new LambdaQueryWrapper<SwapAffiliateWithdrawDO>()
                .eq(SwapAffiliateWithdrawDO::getUserId, userId)
                .eq(SwapAffiliateWithdrawDO::getSiteId, siteId)
                .in(SwapAffiliateWithdrawDO::getStatus, status)
                .gt(SwapAffiliateWithdrawDO::getCreateTime, currentMonthBegin));
    }
}