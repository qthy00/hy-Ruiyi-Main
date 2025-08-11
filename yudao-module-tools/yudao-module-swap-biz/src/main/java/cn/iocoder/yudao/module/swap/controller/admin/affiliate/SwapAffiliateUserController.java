package cn.iocoder.yudao.module.swap.controller.admin.affiliate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.*;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordStatusEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawStatusEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateRecordService;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateWithdrawService;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateWithdrawSummaryRespBO;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.UserAffiliateSummaryRespBO;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static java.util.Arrays.asList;

import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateUserService;

@Tag(name = "管理后台 - Swap分销用户")
@RestController
@RequestMapping("/swap/affiliate-user")
@Validated
public class SwapAffiliateUserController {

    @Resource
    private SwapAffiliateUserService affiliateUserService;

    @Resource
    private SwapAffiliateRecordService affiliateRecordService;

    @Resource
    private SwapAffiliateWithdrawService affiliateWithdrawService;

    @Resource
    private MemberUserApi memberUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建分销用户")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-user:create')")
    public CommonResult<Long> createAffiliateUser(@Valid @RequestBody SwapAffiliateUserSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        return success(affiliateUserService.createAffiliateUser(createReqVO));
    }

    @PutMapping("/update-bind-user")
    @Operation(summary = "修改推广员")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-user:update-bind-user')")
    public CommonResult<Boolean> updateAffiliateUser(@Valid @RequestBody SwapAffiliateUserSaveReqVO updateReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        updateReqVO.setSiteId(siteId);
        affiliateUserService.updateAffiliateUserId(updateReqVO);
        return success(true);
    }

    @PutMapping("/clear-bind-user")
    @Operation(summary = "清除推广员")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-user:clear-bind-user')")
    public CommonResult<Boolean> clearBindUser(@Valid @RequestBody SwapAffiliateUserSaveReqVO updateReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        updateReqVO.setSiteId(siteId);
        affiliateUserService.updateAffiliateUserId(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-brokerage-enable")
    @Operation(summary = "修改推广资格")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-user:update-brokerage-enable')")
    public CommonResult<Boolean> updateBrokerageEnabled(@Valid @RequestBody AffiliateUserUpdateEnabledReqVO updateReqVO) {
        affiliateUserService.updateAffiliateUserEnabled(updateReqVO);
        return success(true);
    }


    @GetMapping("/get")
    @Operation(summary = "获得分销用户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-user:query')")
    public CommonResult<AffiliateUserRespVO> getAffiliateUser(@RequestParam("id") Long id) {
        SwapAffiliateUserDO affiliateUser = affiliateUserService.getAffiliateUser(id);
        if(affiliateUser == null) {
            return CommonResult.success(null);
        }
        MemberUserRespDTO user = memberUserApi.getUser(id);
        AffiliateUserRespVO respVO = BeanUtils.toBean(affiliateUser, AffiliateUserRespVO.class);
        if(user != null){
            respVO.setNickname(user.getNickname()).setAvatar(user.getAvatar());
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得分销用户分页")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-user:query')")
    public CommonResult<PageResult<AffiliateUserRespVO>> getAffiliateUserPage(@Valid SwapAffiliateUserPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<SwapAffiliateUserDO> pageResult = affiliateUserService.getAffiliateUserPage(pageReqVO);
        if(CollUtil.isEmpty(pageResult.getList())){
            return success(PageResult.empty());
        }

        Set<Long> userIds = convertSet(pageResult.getList(), SwapAffiliateUserDO::getId);
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(userIds);
        // 合计分佣的推广订单
        Map<Long, UserAffiliateSummaryRespBO> userOrderSummaryMap = affiliateRecordService.getUserBrokerageSummaryMapByUserId(
                userIds, AffiliateRecordBizTypeEnum.ORDER.getType(), AffiliateRecordStatusEnum.SETTLEMENT.getStatus());
        // 合计分佣的推广用户
        // TODO @疯狂：转成 map 批量读取
        Map<Long, Long> brokerageUserCountMap = convertMap(userIds,
                userId -> userId,
                userId -> affiliateUserService.getBrokerageUserCountByBindUserId(userId, null, null));

        // 合计分佣的提现
        Map<Long, AffiliateWithdrawSummaryRespBO> withdrawMap = affiliateWithdrawService.getWithdrawSummaryMapByUserId(
                userIds, asList(AffiliateWithdrawStatusEnum.AUDIT_SUCCESS, AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS));
        // 拼接返回
        PageResult<AffiliateUserRespVO> result = BeanUtils.toBean(pageResult, AffiliateUserRespVO.class);

        for (AffiliateUserRespVO userVO : result.getList()) {
            MemberUserRespDTO member = userMap.get(userVO.getId());
            // 用户信息
            userVO.setNickname(member.getNickname()).setAvatar(member.getAvatar());
            // 推广用户数量
            userVO.setBrokerageUserCount(MapUtil.getInt(brokerageUserCountMap, userVO.getId(), 0));
            // 推广订单数量、推广订单金额
            Optional<UserAffiliateSummaryRespBO> orderSummaryOptional = Optional.ofNullable(userOrderSummaryMap.get(userVO.getId()));
            userVO.setBrokerageOrderCount(orderSummaryOptional.map(UserAffiliateSummaryRespBO::getCount).orElse(0))
                    .setBrokerageOrderPrice(orderSummaryOptional.map(UserAffiliateSummaryRespBO::getPrice).orElse(0));
            // 已提现次数、已提现金额
            Optional<AffiliateWithdrawSummaryRespBO> withdrawSummaryOptional = Optional.ofNullable(withdrawMap.get(userVO.getId()));
            userVO.setWithdrawCount(withdrawSummaryOptional.map(AffiliateWithdrawSummaryRespBO::getCount).orElse(0))
                    .setWithdrawPrice(withdrawSummaryOptional.map(AffiliateWithdrawSummaryRespBO::getPrice).orElse(0));
        }
        return success(result);
    }


}