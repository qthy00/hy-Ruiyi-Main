package cn.iocoder.yudao.module.swap.controller.app.affiliate;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordRespVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateProductPriceRespVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateRecordRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateRecordDO;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - Swap佣金记录")
@RestController
@RequestMapping("/swap/affiliate-record")
@Validated
public class AppSwapAffiliateRecordController {

    @Resource
    private SwapAffiliateRecordService affiliateRecordService;

    @GetMapping("/get-product-brokerage-price")
    @Operation(summary = "获得佣金记录")
    @Parameter(name = "spuId", description = "编号", required = true, example = "1024")
    public CommonResult<AppAffiliateProductPriceRespVO> getAffiliateRecord(@RequestParam("spuId") Long spuId) {
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        return success(affiliateRecordService.calculateProductBrokeragePrice(userId, siteId, spuId));
    }

    @GetMapping("/page")
    @Operation(summary = "获得分销记录分页")
    public CommonResult<PageResult<AppAffiliateRecordRespVO>> getAffiliateRecordPage(@Valid SwapAffiliateRecordPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        Long userId = getLoginUserId();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setUserId(userId);
        PageResult<SwapAffiliateRecordDO> pageResult = affiliateRecordService.getAffiliateRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AppAffiliateRecordRespVO.class));
    }


}