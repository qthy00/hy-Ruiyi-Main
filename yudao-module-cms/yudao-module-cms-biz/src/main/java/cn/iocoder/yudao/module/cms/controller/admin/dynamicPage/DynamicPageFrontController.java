package cn.iocoder.yudao.module.cms.controller.admin.dynamicPage;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.collections4.MapUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 19:06
 **/
@Tag(name = "管理后台 - 自定义动态模板页面管理")
@RestController
@RequestMapping("/cms/dynamic")
@Validated
public class DynamicPageFrontController {


    @Resource
    private CmsDynamicPageService dynamicPageService;

    @GetMapping("/page")
    @Operation(summary = "获取自定义动态模板页面")
    @PreAuthorize("@ss.hasPermission('cms:staticize:query')")
    public void handleDynamicPageRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, String> parameters = ServletUtils.getParamMap(request);
        String requestURI = request.getRequestURI();

        Long siteId = MapUtils.getLong(parameters, "sid", 0L);
        String publishPipeCode = parameters.get("pp");
        boolean preview = MapUtils.getBoolean(parameters, "preview", false);
        dynamicPageService.generateDynamicPage(requestURI,
                siteId, publishPipeCode, preview, parameters, response);
    }
}
