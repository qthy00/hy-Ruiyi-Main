package cn.iocoder.yudao.module.swap.dal.mysql.affiliate;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.SortingField;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.SwapAffiliateUserPageReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateUserChildSummaryRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 分销用户 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface SwapAffiliateUserMapper extends BaseMapperX<SwapAffiliateUserDO> {

    default PageResult<SwapAffiliateUserDO> selectPage(SwapAffiliateUserPageReqVO reqVO, List<Long> ids) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SwapAffiliateUserDO>()
                .inIfPresent(SwapAffiliateUserDO::getId, ids)
                .betweenIfPresent(SwapAffiliateUserDO::getBindUserTime, reqVO.getBindUserTime())
                .eqIfPresent(SwapAffiliateUserDO::getBrokerageEnabled, reqVO.getBrokerageEnabled())
                .betweenIfPresent(SwapAffiliateUserDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(SwapAffiliateUserDO::getSiteId, reqVO.getSiteId())
                .orderByDesc(SwapAffiliateUserDO::getId));
    }

    default void updateBindUserIdAndBindUserTimeToNull(@NotNull(message = "分销用户编号不能为空") Long userId){
        update(null, new LambdaUpdateWrapper<SwapAffiliateUserDO>()
                .eq(SwapAffiliateUserDO::getId, userId)
                .set(SwapAffiliateUserDO::getBindUserId, null)
                .set(SwapAffiliateUserDO::getBindUserTime, null));
    }

    default void updateEnabledFalseAndBrokerageTimeToNull(Long id) {
        update(null, new LambdaUpdateWrapper<SwapAffiliateUserDO>()
                .eq(SwapAffiliateUserDO::getId, id)
                .set(SwapAffiliateUserDO::getBrokerageEnabled, false)
                .set(SwapAffiliateUserDO::getBrokerageTime, null));
    }

    /**
     * 获得被 bindUserIds 推广的用户编号数组
     *
     * @param bindUserIds 推广员编号数组
     * @return 用户编号数组
     */
    default List<Long> selectIdListByBindUserIdIn(Collection<Long> bindUserIds, LocalDateTime time) {
        return Convert.toList(Long.class,
                selectObjs(new LambdaQueryWrapperX<SwapAffiliateUserDO>()
                        .select(Collections.singletonList(SwapAffiliateUserDO::getId)) // 只查询 id 字段，加速返回速度
                        .in(SwapAffiliateUserDO::getBindUserId, bindUserIds)
                        .gt(time != null, SwapAffiliateUserDO::getBindUserTime, time)
                ));
    }

    /**
     * 更新用户可用佣金（增加）
     *
     * @param id        用户编号
     * @param incrCount 增加佣金（正数）
     */
    default void updatePriceIncr(Long id, Integer incrCount) {
        Assert.isTrue(incrCount > 0);
        LambdaUpdateWrapper<SwapAffiliateUserDO> lambdaUpdateWrapper = new LambdaUpdateWrapper<SwapAffiliateUserDO>()
                .setSql(" brokerage_price = brokerage_price + " + incrCount)
                .eq(SwapAffiliateUserDO::getId, id);
        update(null, lambdaUpdateWrapper);
    }

    /**
     * 更新用户可用佣金（减少）
     * 注意：理论上佣金可能已经提现，这时会扣出负数，确保平台不会造成损失
     *
     * @param id        用户编号
     * @param incrCount 增加佣金（负数）
     * @return 更新行数
     */
    default int updatePriceDecr(Long id, Integer incrCount) {
        Assert.isTrue(incrCount < 0);
        LambdaUpdateWrapper<SwapAffiliateUserDO> lambdaUpdateWrapper = new LambdaUpdateWrapper<SwapAffiliateUserDO>()
                .setSql(" brokerage_price = brokerage_price + " + incrCount) // 负数，所以使用 + 号
                .eq(SwapAffiliateUserDO::getId, id);
        return update(null, lambdaUpdateWrapper);
    }

    IPage<AppAffiliateUserChildSummaryRespVO> selectSummaryPageByUserId(Page<?> page,
                                                                        @Param("bizType") Integer bizType,
                                                                        @Param("status") Integer status,
                                                                        @Param("ids") Collection<Long> ids,
                                                                        @Param("sortingField") SortingField sortingField,
                                                                        @Param("siteId") Long siteId);

    /**
     * 更新用户冻结佣金（增加）
     *
     * @param id        用户编号
     * @param incrCount 增加冻结佣金（正数）
     */
    default void updateFrozenPriceIncr(Long id, Integer incrCount) {
        Assert.isTrue(incrCount > 0);
        LambdaUpdateWrapper<SwapAffiliateUserDO> lambdaUpdateWrapper = new LambdaUpdateWrapper<SwapAffiliateUserDO>()
                .setSql(" frozen_price = frozen_price + " + incrCount)
                .eq(SwapAffiliateUserDO::getId, id);
        update(null, lambdaUpdateWrapper);
    }

    /**
     * 更新用户冻结佣金（减少）
     * 注意：理论上冻结佣金可能已经解冻，这时会扣出负数，确保平台不会造成损失
     *
     * @param id        用户编号
     * @param incrCount 减少冻结佣金（负数）
     */
    default void updateFrozenPriceDecr(Long id, Integer incrCount) {
        Assert.isTrue(incrCount < 0);
        LambdaUpdateWrapper<SwapAffiliateUserDO> lambdaUpdateWrapper = new LambdaUpdateWrapper<SwapAffiliateUserDO>()
                .setSql(" frozen_price = frozen_price + " + incrCount) // 负数，所以使用 + 号
                .eq(SwapAffiliateUserDO::getId, id);
        update(null, lambdaUpdateWrapper);
    }

    /**
     * 更新用户冻结佣金（减少）, 更新用户佣金（增加）
     *
     * @param id        用户编号
     * @param incrCount 减少冻结佣金（负数）
     * @return 更新条数
     */
    default int updateFrozenPriceDecrAndPriceIncr(Long id, Integer incrCount){
        Assert.isTrue(incrCount < 0);
        LambdaUpdateWrapper<SwapAffiliateUserDO> lambdaUpdateWrapper = new LambdaUpdateWrapper<SwapAffiliateUserDO>()
                .setSql(" frozen_price = frozen_price + " + incrCount + // 负数，所以使用 + 号
                        ", brokerage_price = brokerage_price + " + -incrCount) // 负数，所以使用 - 号
                .eq(SwapAffiliateUserDO::getId, id)
                .ge(SwapAffiliateUserDO::getFrozenPrice, -incrCount); // cas 逻辑
        return update(null, lambdaUpdateWrapper);
    }
}