package cn.iocoder.yudao.module.member.controller.admin.securityScoreConfig;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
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

import cn.iocoder.yudao.module.member.controller.admin.securityScoreConfig.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.securityScoreConfig.SecurityScoreConfigDO;
import cn.iocoder.yudao.module.member.service.securityScoreConfig.SecurityScoreConfigService;

@Tag(name = "管理后台 - 账户安全等级分值配置")
@RestController
@RequestMapping("/member/security-score-config")
@Validated
public class SecurityScoreConfigController {

    @Resource
    private SecurityScoreConfigService securityScoreConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建账户安全等级分值配置")
    @PreAuthorize("@ss.hasPermission('member:security-score-config:create')")
    public CommonResult<Long> createSecurityScoreConfig(@Valid @RequestBody SecurityScoreConfigSaveReqVO createReqVO) {
        return success(securityScoreConfigService.createSecurityScoreConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新账户安全等级分值配置")
    @PreAuthorize("@ss.hasPermission('member:security-score-config:update')")
    public CommonResult<Boolean> updateSecurityScoreConfig(@Valid @RequestBody SecurityScoreConfigSaveReqVO updateReqVO) {
        securityScoreConfigService.updateSecurityScoreConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除账户安全等级分值配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:security-score-config:delete')")
    public CommonResult<Boolean> deleteSecurityScoreConfig(@RequestParam("id") Long id) {
        securityScoreConfigService.deleteSecurityScoreConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得账户安全等级分值配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:security-score-config:query')")
    public CommonResult<SecurityScoreConfigRespVO> getSecurityScoreConfig(@RequestParam("id") Long id) {
        SecurityScoreConfigDO securityScoreConfig = securityScoreConfigService.getSecurityScoreConfig(id);
        return success(BeanUtils.toBean(securityScoreConfig, SecurityScoreConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得账户安全等级分值配置分页")
    @PreAuthorize("@ss.hasPermission('member:security-score-config:query')")
    public CommonResult<PageResult<SecurityScoreConfigRespVO>> getSecurityScoreConfigPage(@Valid SecurityScoreConfigPageReqVO pageReqVO) {
        PageResult<SecurityScoreConfigDO> pageResult = securityScoreConfigService.getSecurityScoreConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SecurityScoreConfigRespVO.class));
    }

}