package cn.iocoder.yudao.module.cms.controller.admin.core;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.cms.controller.admin.core.vo.CmsDynamicPageTypeVO;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 00:46
 **/
@Tag(name = "管理后台 - 核心管理")
@RestController
@RequestMapping("/cms")
@Validated
public class CoreController {

    @GetMapping("/dynamicPageTypes")
    @Operation(summary = "获取系统动态模板")
    @PreAuthorize("@ss.hasPermission('cms:staticize:query')")
    public CommonResult<List<CmsDynamicPageTypeVO>> getDynamicPageTypes() {
        List<CmsDynamicPageTypeVO> list = ContentCoreUtils.getDynamicPageTypes().stream()
                .map(CmsDynamicPageTypeVO::newInstance).toList();
        return success(list);
    }

}
