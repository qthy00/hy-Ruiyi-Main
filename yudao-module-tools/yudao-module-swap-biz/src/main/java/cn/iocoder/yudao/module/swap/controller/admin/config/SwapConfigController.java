package cn.iocoder.yudao.module.swap.controller.admin.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.swap.controller.admin.config.vo.SwapConfigRespVO;
import cn.iocoder.yudao.module.swap.controller.admin.config.vo.SwapConfigSaveReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.module.swap.service.config.SwapConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - Swap交易中心配置")
@RestController
@RequestMapping("/swap/config")
@Validated
public class SwapConfigController {

    @Resource
    private SwapConfigService configService;

    @PostMapping("/save")
    @Operation(summary = "更新交易中心配置")
    @PreAuthorize("@ss.hasPermission('swap:config:update')")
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