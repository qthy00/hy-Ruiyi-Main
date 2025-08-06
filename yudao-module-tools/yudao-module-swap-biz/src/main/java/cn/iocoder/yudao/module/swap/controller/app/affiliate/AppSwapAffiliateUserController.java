package cn.iocoder.yudao.module.swap.controller.app.affiliate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.AffiliateUserRespVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.AffiliateUserUpdateEnabledReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.SwapAffiliateUserPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.SwapAffiliateUserSaveReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordStatusEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawStatusEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateRecordService;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateUserService;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateWithdrawService;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateWithdrawSummaryRespBO;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.UserAffiliateSummaryRespBO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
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
        Long firstBrokerageUserCount = affiliateUserService.getBrokerageUserCountByBindUserId(userId, 1);
        // 统计分销用户数量（二级）
        Long secondBrokerageUserCount = affiliateUserService.getBrokerageUserCountByBindUserId(userId, 2);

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
    public CommonResult<Long> bindAffiliateUser(@Valid @RequestBody AppSwapAffiliateUserSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        createReqVO.setSiteId(siteId);
        createReqVO.setUserId(userId);
        return success(affiliateUserService.bindAffiliateUser(createReqVO));
    }

}