package cn.iocoder.yudao.module.cms.member.controller.app;


import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.filter.TokenAuthenticationFilter;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.member.service.dynamicPage.*;
import cn.iocoder.yudao.module.cms.service.dynamicPage.DynamicsPageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;


@Tag(name = "用户APP - 会员个人中心")
@Slf4j
@RestController
@RequiredArgsConstructor
public class MemberAccountController {

    private final DynamicsPageService dynamicPageService;

    private final TokenAuthenticationFilter authenticationFilter;

    @GetMapping(AccountCenterDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员中心页")
    @PermitAll
    public void accountCentre(@RequestParam("sid") Long siteId,
                              @RequestParam("pp") String publishPipeCode,
                              @RequestParam(required = false, defaultValue = "false") Boolean preview,
                              HttpServletResponse response)
            throws IOException {
        Map<String, String> parameters = ServletUtils.getParameters();
        String requestURI = Objects.requireNonNull(ServletUtils.getRequest()).getRequestURI();
        parameters.put("uri", requestURI);
        String memberId = getMemberId();
        parameters.put("memberId", memberId);
        this.dynamicPageService.generateDynamicPage(AccountCenterDynamicPageType.TYPE,
                siteId, publishPipeCode, preview, parameters, response);
    }


    @GetMapping(AccountSettingDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员设置页")
    @PermitAll
    public void accountSetting(@RequestParam Long sid,
                               @RequestParam String pp,
                               @RequestParam(required = false, defaultValue = "false") Boolean preview,
                               HttpServletResponse response) throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        String requestURI = Objects.requireNonNull(ServletUtils.getRequest()).getRequestURI();
        parameters.put("uri", requestURI);
        String memberId = getMemberId();
        parameters.put("memberId", memberId);
        this.dynamicPageService.generateDynamicPage(AccountSettingDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }

    @GetMapping(AccountFavoriteDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员收藏页")
    @PermitAll
    public void accountFavorite(@RequestParam Long sid,
                                @RequestParam String pp,
                                @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        String requestURI = Objects.requireNonNull(ServletUtils.getRequest()).getRequestURI();
        parameters.put("uri", requestURI);
        String memberId = getMemberId();
        parameters.put("memberId", memberId);
        this.dynamicPageService.generateDynamicPage(AccountFavoriteDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }
    
    
    @GetMapping(MemberCenterDynamicPageType.REQUEST_PATH)
    @Operation(summary = "个人中心页")
    @PermitAll
    public void memberCentre(@PathVariable Long memberId,
                              @RequestParam(value = "type", required = false, defaultValue = "") String type,
                              @RequestParam("sid") Long siteId,
                              @RequestParam("pp") String publishPipeCode,
                              @RequestParam(value = "page", required = false, defaultValue = "1") @Min(1) Integer page,
                              @RequestParam(required = false, defaultValue = "false") Boolean preview,
                              HttpServletResponse response)
            throws IOException {
        Map<String, String> parameters = ServletUtils.getParameters();
        String requestURI = Objects.requireNonNull(ServletUtils.getRequest()).getRequestURI();
        parameters.put("uri", requestURI);
        parameters.put("memberId", memberId.toString());
        String userId = getMemberId();
        parameters.put("userId", userId);

        this.dynamicPageService.generateDynamicPage(MemberCenterDynamicPageType.TYPE,
                siteId, publishPipeCode, preview, parameters, response);
    }

    @GetMapping(AccountLoginDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员登录页")
    @PermitAll
    public void memberLogin(@RequestParam("sid") Long siteId,
                            @RequestParam("pp") String publishPipeCode,
                            @RequestParam(required = false, defaultValue = "false") Boolean preview,
                            HttpServletResponse response)
            throws IOException {

        this.dynamicPageService.generateDynamicPage(AccountLoginDynamicPageType.TYPE,
                siteId, publishPipeCode, preview, ServletUtils.getParameters(), response);
    }

    @GetMapping(AccountRegisterDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员注册页")
    @PermitAll
    public void memberRegister(@RequestParam("sid") Long siteId,
                            @RequestParam("pp") String publishPipeCode,
                            @RequestParam(required = false, defaultValue = "false") Boolean preview,
                            HttpServletResponse response)
            throws IOException {

        this.dynamicPageService.generateDynamicPage(AccountRegisterDynamicPageType.TYPE,
                siteId, publishPipeCode, preview, ServletUtils.getParameters(), response);
    }

    @GetMapping(AccountForgetPasswordDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员找回密码页")
    @PermitAll
    public void memberResetPassword(@RequestParam("sid") Long siteId,
                                    @RequestParam("pp") String publishPipeCode,
                                    @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                    HttpServletResponse response) throws IOException {

        this.dynamicPageService.generateDynamicPage(AccountForgetPasswordDynamicPageType.TYPE,
                siteId, publishPipeCode, preview, ServletUtils.getParameters(), response);
    }






    @GetMapping(AccountSecurityDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员账户安全页")
    @PermitAll
    public void accountPassword(@RequestParam Long sid,
                                @RequestParam String pp,
                                @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        String requestURI = Objects.requireNonNull(ServletUtils.getRequest()).getRequestURI();
        parameters.put("uri", requestURI);
        String memberId = getMemberId();
        parameters.put("memberId", memberId);

        this.dynamicPageService.generateDynamicPage(AccountSecurityDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }


    @GetMapping(AccountBindEmailDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员绑定邮箱页")
    @PermitAll
    public void accountChangeEmail(@RequestParam Long sid,
                                   @RequestParam String pp,
                                   @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                   HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        String requestURI = Objects.requireNonNull(ServletUtils.getRequest()).getRequestURI();
        parameters.put("uri", requestURI);
        String memberId = getMemberId();
        parameters.put("memberId", memberId);

        this.dynamicPageService.generateDynamicPage(AccountBindEmailDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }




    @GetMapping(AccountContributeDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员投稿页")
    @PermitAll
    public void accountContribute(@RequestParam Long sid,
                                  @RequestParam String pp,
                                  @RequestParam(value = "cid", required = false) Long contentId,
                                  @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                  HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        String requestURI = Objects.requireNonNull(ServletUtils.getRequest()).getRequestURI();
        parameters.put("uri", requestURI);
        String memberId = getMemberId();
        parameters.put("memberId", memberId);

        this.dynamicPageService.generateDynamicPage(AccountContributeDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }


    private String getMemberId() {
        String token = ServletUtils.getCookie("Authorization");
        Integer userType = UserTypeEnum.MEMBER.getValue();
        LoginUser loginUser = authenticationFilter.buildLoginUserByToken(token, userType);
        if (loginUser != null) {
            TenantContextHolder.setTenantId(loginUser.getTenantId());
            return loginUser.getId().toString();
        }
        return null;
    }
}

