package cn.iocoder.yudao.module.cms.dynamic.controller.app;


import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.filter.TokenAuthenticationFilter;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.dynamic.service.CmsDynamicPageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

/**
 * @author Lilia
 * @Description 自定义动态模板页面管理控制器
 * @date 2025/4/3 12:26
 **/
@Tag(name = "用户APP - 自定义动态模板页面")
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/dynamic/page")
public class AppDynamicPageController {

	private final CmsDynamicPageService dynamicPageService;

	private final TokenAuthenticationFilter authenticationFilter;

	@GetMapping
	@PermitAll
	public void handleDynamicPageRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
		Map<String, String> parameters = ServletUtils.getParameters();
		String token = ServletUtils.getCookie("Authorization");
		String tenantId = ServletUtils.getCookie("Tenant-Id");
		if(StringUtils.isNotEmpty(tenantId)){
			TenantContextHolder.setTenantId(Long.valueOf(tenantId));
		}
		Integer userType = UserTypeEnum.MEMBER.getValue();
		LoginUser loginUser = authenticationFilter.buildLoginUserByToken(token, userType);
		if (loginUser != null) {
			parameters.put("memberId", loginUser.getId().toString());
			TenantContextHolder.setTenantId(loginUser.getTenantId());
		}

		String requestURI = request.getRequestURI();
		parameters.put("uri", requestURI);
		String newStr = requestURI.replace(CmsDynamicPageService.DYNAMIC_PATH_PREFIX, "");
		// TODO 传入登录用户信息、租户ID
		Long siteId = MapUtils.getLong(parameters, "sid", 0L);
		String publishPipeCode = parameters.get("pp");
		boolean preview = MapUtils.getBoolean(parameters, "preview", false);



		this.dynamicPageService.generateDynamicPage(newStr,
				siteId, publishPipeCode, preview, parameters, response);
	}
}
