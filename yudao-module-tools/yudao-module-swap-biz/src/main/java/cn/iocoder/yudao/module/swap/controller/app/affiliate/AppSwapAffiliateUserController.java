package cn.iocoder.yudao.module.swap.controller.app.affiliate;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordStatusEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawStatusEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateRecordService;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateUserService;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateWithdrawService;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateWithdrawSummaryRespBO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.Optional;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static java.util.Arrays.asList;

@Tag(name = "用户 APP - Swap分销用户")
@RestController
@RequestMapping("/swap/affiliate-user")
@Validated
public class AppSwapAffiliateUserController {

    @Resource
    private SwapAffiliateUserService affiliateUserService;

    @Resource
    private SwapAffiliateRecordService affiliateRecordService;

    @Resource
    private SwapAffiliateWithdrawService affiliateWithdrawService;

    @Resource
    private MemberUserApi memberUserApi;

    @GetMapping("/get")
    @Operation(summary = "获得个人分销信息")
    public CommonResult<AppAffiliateUserRespVO> getBrokerageUser() {
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        Optional<SwapAffiliateUserDO> user = Optional.ofNullable(affiliateUserService.getOrCreateBrokerageUser(userId, siteId));
        // 返回数据
        AppAffiliateUserRespVO respVO = new AppAffiliateUserRespVO()
                .setBrokerageEnabled(user.map(SwapAffiliateUserDO::getBrokerageEnabled).orElse(false))
                .setBrokeragePrice(user.map(SwapAffiliateUserDO::getBrokeragePrice).orElse(0))
                .setFrozenPrice(user.map(SwapAffiliateUserDO::getFrozenPrice).orElse(0));
        return success(respVO);
    }

    @GetMapping("/get-summary")
    @Operation(summary = "获得个人分销统计")
    public CommonResult<AppAffiliateUserMySummaryRespVO> getBrokerageUserSummary() {
        // 查询当前登录用户信息
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        SwapAffiliateUserDO brokerageUser = affiliateUserService.getAffiliateUser(userId);
        // 统计用户昨日的佣金
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        LocalDateTime beginTime = LocalDateTimeUtil.beginOfDay(yesterday);
        LocalDateTime endTime = LocalDateTimeUtil.endOfDay(yesterday);
        Integer yesterdayPrice = affiliateRecordService.getSummaryPriceByUserId(userId, siteId,
                AffiliateRecordBizTypeEnum.ORDER, AffiliateRecordStatusEnum.SETTLEMENT, beginTime, endTime);
        // 统计用户提现的佣金
        Integer withdrawPrice = affiliateWithdrawService.getWithdrawSummaryListByUserId(Collections.singleton(userId),
                        asList(AffiliateWithdrawStatusEnum.AUDIT_SUCCESS, AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS)).stream()
                .findFirst().map(AffiliateWithdrawSummaryRespBO::getPrice).orElse(0);
        // 统计分销用户数量（一级）
        Long firstBrokerageUserCount = affiliateUserService.getBrokerageUserCountByBindUserId(userId, 1, null);
        // 统计分销用户数量（二级）
        Long secondBrokerageUserCount = affiliateUserService.getBrokerageUserCountByBindUserId(userId, 2, null);
        // 拼接返回
        AppAffiliateUserMySummaryRespVO respVO = new AppAffiliateUserMySummaryRespVO()
                .setYesterdayPrice(ObjUtil.defaultIfNull(yesterdayPrice, 0))
                .setWithdrawPrice(ObjUtil.defaultIfNull(withdrawPrice, 0))
                .setBrokeragePrice(0).setFrozenPrice(0)
                .setFirstBrokerageUserCount(ObjUtil.defaultIfNull(firstBrokerageUserCount, 0L))
                .setSecondBrokerageUserCount(ObjUtil.defaultIfNull(secondBrokerageUserCount, 0L));
        // 设置 brokeragePrice、frozenPrice 字段
        Optional.ofNullable(brokerageUser)
                .ifPresent(user ->
                        respVO.setBrokeragePrice(user.getBrokeragePrice())
                                .setFrozenPrice(user.getFrozenPrice()));
        return success(respVO);
    }


    @GetMapping("/summary")
    @Operation(summary = "获得分销统计")
    public CommonResult<AppAffiliateUserMySummaryRespVO> getAffiliateUserSummary() {
        // 查询当前登录用户信息
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        SwapAffiliateUserDO brokerageUser = affiliateUserService.getOrCreateBrokerageUser(userId, siteId);
        // 统计月增长率
        BigDecimal monthIncrease = getMonthIncrease(userId, siteId);
        // 统计累计佣金
        Integer totalBrokeragePrice = Optional.ofNullable(affiliateRecordService.getSummaryPriceByUserId(
                userId, siteId,
                AffiliateRecordBizTypeEnum.ORDER,
                AffiliateRecordStatusEnum.SETTLEMENT,
                null, null)).orElse(0);
        // 统计用户累计已提现的佣金
        Integer withdrawPrice = affiliateWithdrawService.getWithdrawSummaryListByUserId(Collections.singleton(userId),
                        asList(AffiliateWithdrawStatusEnum.AUDIT_SUCCESS, AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS))
                .stream()
                .findFirst()
                .map(AffiliateWithdrawSummaryRespBO::getPrice)
                .orElse(0);
        // 统计月提现数
        Long monthWithdrawCount = affiliateWithdrawService.getMonthWithdrawCountByUserId(userId, siteId);
        // 统计分销用户数量（一级）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentMonthFirstDay = now.with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime currentMonthBegin = LocalDateTimeUtil.beginOfDay(currentMonthFirstDay);
        Long affiliateUserCount = affiliateUserService.getBrokerageUserCountByBindUserId(userId, null, null);
        Long monthUserCount = affiliateUserService.getBrokerageUserCountByBindUserId(userId, null, currentMonthBegin);
        // 拼接返回
        AppAffiliateUserMySummaryRespVO respVO = new AppAffiliateUserMySummaryRespVO()
                .setTotalBrokeragePrice(totalBrokeragePrice)
                .setMonthIncrease(monthIncrease)
                .setWithdrawPrice(ObjUtil.defaultIfNull(withdrawPrice, 0))
                .setMonthWithdrawCount(monthWithdrawCount)
                .setFrozenPrice(0)
                .setUserCount(ObjUtil.defaultIfNull(affiliateUserCount, 0L))
                .setMonthUserCount(ObjUtil.defaultIfNull(monthUserCount, 0L));
        // 设置 brokeragePrice、frozenPrice 字段
        Optional.ofNullable(brokerageUser)
                .ifPresent(user ->
                        respVO.setBrokeragePrice(user.getBrokeragePrice())
                                .setFrozenPrice(user.getFrozenPrice()));
        return success(respVO);
    }


    private BigDecimal getMonthIncrease(Long userId, Long siteId) {
        LocalDateTime now = LocalDateTime.now();
        // 2. 计算上月的起止时间（上月1日0点至上月最后一天23:59:59）
        LocalDateTime lastMonthFirstDay = now.minusMonths(1).with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime lastMonthLastDay = now.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
        LocalDateTime lastMonthBegin = LocalDateTimeUtil.beginOfDay(lastMonthFirstDay);
        LocalDateTime lastMonthEnd = LocalDateTimeUtil.endOfDay(lastMonthLastDay);

        // 3. 计算本月的起止时间（本月1日0点至当前时间）
        LocalDateTime currentMonthFirstDay = now.with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime currentMonthBegin = LocalDateTimeUtil.beginOfDay(currentMonthFirstDay);
        LocalDateTime currentMonthEnd = LocalDateTimeUtil.endOfDay(now); // 截止到今天结束

        // 4. 查询上月总佣金和本月累计佣金（处理null为0）
        Integer lastMonthTotal = Optional.ofNullable(affiliateRecordService.getSummaryPriceByUserId(
                userId, siteId,
                AffiliateRecordBizTypeEnum.ORDER,
                AffiliateRecordStatusEnum.SETTLEMENT,
                lastMonthBegin, lastMonthEnd
        )).orElse(0);

        Integer currentMonthTotal = Optional.ofNullable(affiliateRecordService.getSummaryPriceByUserId(
                userId, siteId,
                AffiliateRecordBizTypeEnum.ORDER,
                AffiliateRecordStatusEnum.SETTLEMENT,
                currentMonthBegin, currentMonthEnd
        )).orElse(0);

        // 5. 计算增长率（保留2位小数）
        if (lastMonthTotal == 0) {
            // 上月无数据：本月有值则视为100%增长，否则0%
            return currentMonthTotal > 0 ? new BigDecimal("100.00") : new BigDecimal("0.00");
        } else {
            // 增长率公式：((本月 - 上月) / 上月) * 100%
            return new BigDecimal(currentMonthTotal - lastMonthTotal)
                    .divide(new BigDecimal(lastMonthTotal), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }
    }


    @GetMapping("/child-summary-page")
    @Operation(summary = "获得下级分销统计分页")
    public CommonResult<PageResult<AppAffiliateUserChildSummaryRespVO>> getBrokerageUserChildSummaryPage(
            AppAffiliateUserChildSummaryPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        PageResult<AppAffiliateUserChildSummaryRespVO> pageResult = affiliateUserService.getAffiliateUserChildSummaryPage(pageReqVO, userId, siteId);
        return success(pageResult);
    }

    @PostMapping("/bind")
    @Operation(summary = "创建分销用户")
    public CommonResult<Boolean> bindAffiliateUser(@Valid @RequestBody AppSwapAffiliateUserSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        createReqVO.setSiteId(siteId);
        createReqVO.setUserId(userId);
        affiliateUserService.bindAffiliateUser(createReqVO);
        return success(true);
    }

}