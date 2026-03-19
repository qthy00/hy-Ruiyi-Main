package cn.iocoder.yudao.module.swap.controller.admin.affiliate;

import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.pay.api.notify.dto.PayTransferNotifyReqDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawRejectReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawRespVO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawStatusEnum;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;

import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateWithdrawDO;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateWithdrawService;

@Tag(name = "管理后台 - 佣金提现")
@RestController
@RequestMapping("/swap/affiliate-withdraw")
@Validated
@Slf4j
public class SwapAffiliateWithdrawController {

    @Resource
    private SwapAffiliateWithdrawService affiliateWithdrawService;

    @Resource
    private MemberUserApi memberUserApi;

    @PutMapping("/approve")
    @Operation(summary = "通过申请")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-withdraw:audit')")
    public CommonResult<Boolean> approveBrokerageWithdraw(@RequestParam("id") Long id) {
        affiliateWithdrawService.auditBrokerageWithdraw(id,
                AffiliateWithdrawStatusEnum.AUDIT_SUCCESS, "", getClientIP());
        return success(true);
    }

    @PutMapping("/reject")
    @Operation(summary = "驳回申请")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-withdraw:audit')")
    public CommonResult<Boolean> rejectBrokerageWithdraw(@Valid @RequestBody SwapAffiliateWithdrawRejectReqVO reqVO) {
        affiliateWithdrawService.auditBrokerageWithdraw(reqVO.getId(),
                AffiliateWithdrawStatusEnum.AUDIT_FAIL, reqVO.getAuditReason(), getClientIP());
        return success(true);
    }


    @GetMapping("/get")
    @Operation(summary = "获得佣金提现")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-withdraw:query')")
    public CommonResult<SwapAffiliateWithdrawRespVO> getAffiliateWithdraw(@RequestParam("id") Long id) {
        SwapAffiliateWithdrawDO affiliateWithdraw = affiliateWithdrawService.getAffiliateWithdraw(id);
        MemberUserRespDTO user = memberUserApi.getUser(affiliateWithdraw.getUserId());
        SwapAffiliateWithdrawRespVO respVO = BeanUtils.toBean(affiliateWithdraw, SwapAffiliateWithdrawRespVO.class);
        respVO.setUserNickname(user.getNickname());
        return success(respVO);
    }



    @GetMapping("/page")
    @Operation(summary = "获得佣金提现分页")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-withdraw:query')")
    public CommonResult<PageResult<SwapAffiliateWithdrawRespVO>> getAffiliateWithdrawPage(@Valid SwapAffiliateWithdrawPageReqVO pageReqVO) {
        // 分页查询
        PageResult<SwapAffiliateWithdrawDO> pageResult = affiliateWithdrawService.getAffiliateWithdrawPage(pageReqVO);
        // 拼接信息
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(
                convertSet(pageResult.getList(), SwapAffiliateWithdrawDO::getUserId));
        PageResult<SwapAffiliateWithdrawRespVO> result = BeanUtils.toBean(pageResult, SwapAffiliateWithdrawRespVO.class);
        for (SwapAffiliateWithdrawRespVO vo : result.getList()) {
            vo.setUserNickname(Optional.ofNullable(userMap.get(vo.getUserId())).map(MemberUserRespDTO::getNickname).orElse(null));
        }
        return success(result);
    }


    @PostMapping("/update-transferred")
    @Operation(summary = "更新转账订单为转账成功") // 由 pay-module 支付服务，进行回调，可见 PayNotifyJob
    @PermitAll // 无需登录，安全由 PayDemoOrderService 内部校验实现
    public CommonResult<Boolean> updateBrokerageWithdrawTransferred(@RequestBody PayTransferNotifyReqDTO notifyReqDTO) {
        log.info("[updateAfterRefund][notifyReqDTO({})]", notifyReqDTO);
        affiliateWithdrawService.updateBrokerageWithdrawTransferred(
                Long.parseLong(notifyReqDTO.getMerchantTransferId()), notifyReqDTO.getPayTransferId());
        return success(true);
    }



}