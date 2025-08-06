package cn.iocoder.yudao.module.swap.controller.app.config;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.swap.controller.app.config.vo.AppSwapConfigRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.module.swap.service.config.SwapConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 交易配置")
@RestController
@RequestMapping("/swap/config")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AppSwapConfigController {

    @Resource
    private SwapConfigService swapConfigService;


    @GetMapping("/get")
    @Operation(summary = "获得交易配置")
    @PermitAll
    public CommonResult<AppSwapConfigRespVO> getTradeConfig() {
        Long siteId = ServletUtils.getCurrentSite();
        SwapConfigDO config = ObjUtil.defaultIfNull(swapConfigService.getTradeConfig(siteId), new SwapConfigDO());

        AppSwapConfigRespVO respVO = BeanUtils.toBean(config, AppSwapConfigRespVO.class);
        return success(respVO);
    }

}
