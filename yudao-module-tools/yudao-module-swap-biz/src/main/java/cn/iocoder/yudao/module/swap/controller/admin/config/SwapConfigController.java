package cn.iocoder.yudao.module.swap.controller.admin.config;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.swap.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.module.swap.service.config.SwapConfigService;

@Tag(name = "管理后台 - Swap交易中心配置")
@RestController
@RequestMapping("/swap/config")
@Validated
public class SwapConfigController {

    @Resource
    private SwapConfigService configService;

    @PostMapping("/save")
    @Operation(summary = "更新交易中心配置")
    @PreAuthorize("@ss.hasPermission('swap:config:create')")
    public CommonResult<Boolean> createConfig(@Valid @RequestBody SwapConfigSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        createReqVO.setSiteId(siteId);
        configService.saveSwapConfig(createReqVO);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得交易中心配置")
    @PreAuthorize("@ss.hasPermission('swap:config:query')")
    public CommonResult<SwapConfigRespVO> getConfig() {
        Long siteId = ServletUtils.getCurrentSite();
        SwapConfigDO config = configService.getTradeConfig(siteId);
        return success(BeanUtils.toBean(config, SwapConfigRespVO.class));
    }

}