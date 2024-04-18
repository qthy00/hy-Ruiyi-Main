package cn.iocoder.yudao.module.cms.controller.admin.config;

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

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsConfigDO;
import cn.iocoder.yudao.module.cms.service.config.CmsConfigService;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/17 9:56
 **/

@Tag(name = "管理后台 - 网站基础设置")
@RestController
@RequestMapping("/cms/config")
@Validated
public class CmsConfigController {

    @Resource
    private CmsConfigService configService;

    @PutMapping("/update")
    @Operation(summary = "更新网站基础设置")
    @PreAuthorize("@ss.hasPermission('cms:config:update')")
    public CommonResult<Boolean> updateConfig(@Valid @RequestBody CmsConfigSaveReqVO updateReqVO) {
        configService.updateConfig(updateReqVO);
        return success(true);
    }


    @GetMapping("/get")
    @Operation(summary = "获得网站基础设置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:config:query')")
    public CommonResult<CmsConfigRespVO> getConfig(@RequestParam("siteId") Long siteId) {
        CmsConfigDO config = configService.getConfig(siteId);
        return success(BeanUtils.toBean(config, CmsConfigRespVO.class));
    }

}