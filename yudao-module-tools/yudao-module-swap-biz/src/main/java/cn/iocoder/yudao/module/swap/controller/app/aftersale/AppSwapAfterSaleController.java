package cn.iocoder.yudao.module.swap.controller.app.aftersale;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.swap.controller.app.aftersale.vo.AppSwapAfterSaleCreateReqVO;
import cn.iocoder.yudao.module.swap.controller.app.aftersale.vo.SwapAppAfterSaleRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.module.swap.service.aftersale.SwapAfterSaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 交易售后")
@RestController
@RequestMapping("/swap/after-sale")
@Validated
@Slf4j
public class AppSwapAfterSaleController {

    @Resource
    private SwapAfterSaleService afterSaleService;


    @GetMapping(value = "/page")
    @Operation(summary = "获得售后分页")
    public CommonResult<PageResult<SwapAppAfterSaleRespVO>> getAfterSalePage(PageParam pageParam) {
        PageResult<SwapAfterSaleDO> salePage = afterSaleService.getAfterSalePage(getLoginUserId(), pageParam);
        return success(BeanUtils.toBean(salePage, SwapAppAfterSaleRespVO.class));
    }


    @GetMapping(value = "/get")
    @Operation(summary = "获得售后订单")
    @Parameter(name = "id", description = "售后编号", required = true, example = "1")
    public CommonResult<SwapAppAfterSaleRespVO> getAfterSale(@RequestParam("id") Long id) {
        SwapAfterSaleDO afterSale = afterSaleService.getAfterSale(getLoginUserId(), id);
        return success(BeanUtils.toBean(afterSale, SwapAppAfterSaleRespVO.class));
    }

    @PostMapping(value = "/create")
    @Operation(summary = "申请售后")
    public CommonResult<Long> createAfterSale(@RequestBody AppSwapAfterSaleCreateReqVO createReqVO) {
        return success(afterSaleService.createAfterSale(getLoginUserId(), createReqVO));
    }

    @DeleteMapping(value = "/cancel")
    @Operation(summary = "取消售后")
    @Parameter(name = "id", description = "售后编号", required = true, example = "1")
    public CommonResult<Boolean> cancelAfterSale(@RequestParam("id") Long id) {
        afterSaleService.cancelAfterSale(getLoginUserId(), id);
        return success(true);
    }

}
