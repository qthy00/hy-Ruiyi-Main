package cn.iocoder.yudao.module.swap.controller.app.affiliate;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.dict.core.DictFrameworkUtils;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawPageReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.withdraw.AppAffiliateWithdrawCreateReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.withdraw.AppAffiliateWithdrawRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateWithdrawDO;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateWithdrawService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - 分销提现")
@RestController
@RequestMapping("/swap/affiliate-withdraw")
@Validated
@Slf4j
public class AppAffiliateWithdrawController {

    @Resource
    private SwapAffiliateWithdrawService affiliateWithdrawService;

    static  final String BROKERAGE_WITHDRAW_STATUS = "brokerage_withdraw_status"; // 佣金提现状态


    @GetMapping("/page")
    @Operation(summary = "获得分销提现分页")
    public CommonResult<PageResult<AppAffiliateWithdrawRespVO>> getBrokerageWithdrawPage(SwapAffiliateWithdrawPageReqVO pageReqVO) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();

        pageReqVO.setSiteId(siteId).setUserId(userId);

        PageResult<SwapAffiliateWithdrawDO> pageResult = affiliateWithdrawService.getAffiliateWithdrawPage(pageReqVO);

        PageResult<AppAffiliateWithdrawRespVO> result = BeanUtils.toBean(pageResult, AppAffiliateWithdrawRespVO.class);
        for (AppAffiliateWithdrawRespVO vo : result.getList()) {
            vo.setStatusName(DictFrameworkUtils.parseDictDataLabel(BROKERAGE_WITHDRAW_STATUS, vo.getStatus()));
        }
        return success(result);
    }

    @PostMapping("/create")
    @Operation(summary = "创建分销提现")
    public CommonResult<Long> createBrokerageWithdraw(@RequestBody @Valid AppAffiliateWithdrawCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId).setUserId(userId);
        return success(affiliateWithdrawService.createBrokerageWithdraw(createReqVO));
    }

}
