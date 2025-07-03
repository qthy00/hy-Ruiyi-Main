package cn.iocoder.yudao.module.member.controller.app.auth;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.security.config.SecurityProperties;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.filter.TokenAuthenticationFilter;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.member.controller.app.auth.vo.*;
import cn.iocoder.yudao.module.member.convert.auth.AuthConvert;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.dto.MemberMenuVO;
import cn.iocoder.yudao.module.member.service.auth.MemberAuthService;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import cn.iocoder.yudao.module.system.api.social.SocialClientApi;
import cn.iocoder.yudao.module.system.api.social.dto.SocialWxJsapiSignatureRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.A;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.AUTHORIZATION_BEARER;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.AUTH_NOT_LOGIN;

@Tag(name = "用户 APP - 认证")
@RestController
@RequestMapping("/member/auth")
@Validated
@Slf4j
@RequiredArgsConstructor
public class AppAuthController {


    private final MemberAuthService authService;

    private final SocialClientApi socialClientApi;

    private final SecurityProperties securityProperties;

    private final MemberStatDataService memberStatDataService;

    private final TokenAuthenticationFilter authenticationFilter;

    private final MemberUserService userService;

    private final CmsContentApi contentApi;


    @PermitAll
    @GetMapping("/get-routers")
    @Operation(summary = "获取路由信息")
    public CommonResult<List<AuthInfoRespVO.MenuVO>> getMenuInfo() {

        Long siteId =ServletUtils.getCurrentSite();
        if(siteId != null && siteId == 23L){

            List<CmsToolsDTO> toolsList= contentApi.getToolsListBySiteId(siteId);

            List<AuthInfoRespVO.MenuVO> children = toolsList.stream()
                    .map(tools -> {
                        AuthInfoRespVO.MenuVO childMenu = new AuthInfoRespVO.MenuVO();
                        childMenu.setId(tools.getContentId());
                        childMenu.setSeries(tools.getSeries());
                        childMenu.setName(tools.getName());
                        childMenu.setDescription(tools.getDescription());
                        childMenu.setIcon(tools.getIcon());
                        childMenu.setPath(String.valueOf(tools.getSeries()));
                        childMenu.setComponent(tools.getComponent());
                        return childMenu;
                    })
                    .collect(Collectors.toList());

            AuthInfoRespVO.MenuVO rootMenu = new AuthInfoRespVO.MenuVO();
            rootMenu.setName("工具列表");
            rootMenu.setPath("/t");
            rootMenu.setChildren(children);

            return success(List.of(rootMenu));
        }
        return success(List.of());
    }

    @GetMapping("/get-permission-info")
    @Operation(summary = "获取登录用户的权限信息")
    public CommonResult<AuthInfoRespVO.UserVO> getPermissionInfo() {
        // 1.1 获得用户信息
        MemberUserDO user = userService.getUser(getLoginUserId());
        if (user == null) {
            return success(null);
        }
        return success(new AuthInfoRespVO.UserVO(user.getId(), user.getNickname(), user.getAvatar()));
    }


    @PermitAll
    @GetMapping("/check-username")
    @Operation(summary = "检查用户名是否被占用")
    @Parameter(name = "username", description = "用户名", required = true)
    public CommonResult<Boolean> checkUsername(@RequestParam(value = "username") String username) {
        MemberUserDO user = userService.getUserByUsername(username);
        if (user != null) {
            return error(1_004_404_001, "用户名：[" + username + "] 已被占用");
        }
        return success(true);
    }

    @PermitAll
    @GetMapping("/check-phone")
    @Operation(summary = "检查手机号是否已注册")
    @Parameter(name = "phone", description = "手机号", required = true)
    public CommonResult<Boolean> checkPhone(@RequestParam(value = "phone") String phone) {
        MemberUserDO user = userService.getUserByMobile(phone);
        if (user != null) {
            return error(1_004_404_002, "手机号：[" + phone + "] 已注册，可直接用该手机号登录");
        }
        return success(true);
    }

    @PermitAll
    @GetMapping("/is_login")
    public CommonResult<MemberCacheVO> checkLogin(@RequestParam(required = false, defaultValue = "false") Boolean preview) {
        Long userId = getLoginUserId();
        if(userId == null){
            String token = Objects.requireNonNull(ServletUtils.getRequest()).getHeader("Authorization");
            if (StringUtils.isNotEmpty(token)) {
                // 2. 去除 Token 中带的 Bearer
                int index = token.indexOf(AUTHORIZATION_BEARER + " ");
                token =  index >= 0 ? token.substring(index + 7).trim() : token;
                Integer userType = UserTypeEnum.MEMBER.getValue();
                LoginUser loginUser = authenticationFilter.buildLoginUserByToken(token, userType);
                if (loginUser != null) {
                    TenantContextHolder.setTenantId(loginUser.getTenantId());
                    userId = loginUser.getId();
                }
            }
        }

        if (!IdUtils.validate(userId)) {
            throw exception(AUTH_NOT_LOGIN);
        }

        MemberCacheVO memberCache = memberStatDataService.getMemberCache(userId);

        if (memberCache.getMenus().isEmpty()) {
            memberCache.getMenus().add(new MemberMenuVO("用户中心", "account/center"));
            memberCache.getMenus().add(new MemberMenuVO("账号信息", "account/setting"));
            memberCache.getMenus().add(new MemberMenuVO("修改密码", "account/password"));
            memberCache.getMenus().add(new MemberMenuVO("文章投稿", "account/contribute"));
        }
        return success(memberCache);
    }


    @PostMapping("/register")
    @Operation(summary = "用户注册")
    @PermitAll
    public CommonResult<Boolean> register(@RequestBody @Valid AppRegisterReqVO reqVO) {
        authService.register(reqVO);
        return success(true);
    }

    @PostMapping("/register-no")
    @Operation(summary = "用户注册")
    @PermitAll
    public CommonResult<Boolean> registerWithoutCheck(@RequestBody @Valid AppRegisterNoReqVO reqVO) {
        authService.registerWithoutCheck(reqVO);
        return success(true);
    }

    @PostMapping("/login")
    @Operation(summary = "使用账户 + 密码登录")
    @PermitAll
    public CommonResult<AppAuthLoginRespVO> login(@RequestBody @Valid AppAuthLoginReqVO reqVO) {
        return success(authService.login(reqVO));
    }


    @PostMapping("/logout")
    @Operation(summary = "登出系统")
    @PermitAll
    public CommonResult<Boolean> logout(HttpServletRequest request) {
        String token = SecurityFrameworkUtils.obtainAuthorization(request,
                securityProperties.getTokenHeader(), securityProperties.getTokenParameter());
        if (StrUtil.isNotBlank(token)) {
            authService.logout(token);
        }
        return success(true);
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "刷新令牌")
    @Parameter(name = "refreshToken", description = "刷新令牌", required = true)
    @PermitAll
    public CommonResult<AppAuthLoginRespVO> refreshToken(@RequestParam(value = "refreshToken", defaultValue = "", required = false) String refreshToken) {
        return success(authService.refreshToken(refreshToken));
    }

    // ========== 短信登录相关 ==========

    @PostMapping("/sms-login")
    @Operation(summary = "使用手机 + 验证码登录")
    @PermitAll
    public CommonResult<AppAuthLoginRespVO> smsLogin(@RequestBody @Valid AppAuthSmsLoginReqVO reqVO) {
        return success(authService.smsLogin(reqVO));
    }

    @PostMapping("/send-sms-code")
    @Operation(summary = "发送手机验证码")
    @PermitAll
    public CommonResult<Boolean> sendSmsCode(@RequestBody @Valid AppAuthSmsSendReqVO reqVO) {
        authService.sendSmsCode(getLoginUserId(), reqVO);
        return success(true);
    }

    @PostMapping("/send-email-code")
    @Operation(summary = "发送邮件验证码")
    @PermitAll
    public CommonResult<Boolean> sendEmailCode(@RequestBody @Valid AppAuthEmailSendReqVO reqVO) {
        authService.sendEmailCode(getLoginUserId(), reqVO);
        return success(true);
    }


    @PostMapping("/validate-sms-code")
    @Operation(summary = "校验手机验证码")
    @PermitAll
    public CommonResult<Boolean> validateSmsCode(@RequestBody @Valid AppAuthSmsValidateReqVO reqVO) {
        authService.validateSmsCode(getLoginUserId(), reqVO);
        return success(true);
    }



    // ========== 社交登录相关 ==========

    @GetMapping("/social-auth-redirect")
    @Operation(summary = "社交授权的跳转")
    @Parameters({
            @Parameter(name = "type", description = "社交类型", required = true),
            @Parameter(name = "redirectUri", description = "回调路径")
    })
    @PermitAll
    public CommonResult<String> socialAuthRedirect(@RequestParam("type") Integer type,
                                                   @RequestParam("redirectUri") String redirectUri) {
        return CommonResult.success(authService.getSocialAuthorizeUrl(type, redirectUri));
    }

    @PostMapping("/social-login")
    @Operation(summary = "社交快捷登录，使用 code 授权码", description = "适合未登录的用户，但是社交账号已绑定用户")
    @PermitAll
    public CommonResult<AppAuthLoginRespVO> socialLogin(@RequestBody @Valid AppAuthSocialLoginReqVO reqVO) {
        return success(authService.socialLogin(reqVO));
    }

    @PostMapping("/weixin-mini-app-login")
    @Operation(summary = "微信小程序的一键登录")
    @PermitAll
    public CommonResult<AppAuthLoginRespVO> weixinMiniAppLogin(@RequestBody @Valid AppAuthWeixinMiniAppLoginReqVO reqVO) {
        return success(authService.weixinMiniAppLogin(reqVO));
    }

    @PostMapping("/create-weixin-jsapi-signature")
    @Operation(summary = "创建微信 JS SDK 初始化所需的签名",
            description = "参考 https://developers.weixin.qq.com/doc/offiaccount/OA_Web_Apps/JS-SDK.html 文档")
    @PermitAll
    public CommonResult<SocialWxJsapiSignatureRespDTO> createWeixinMpJsapiSignature(@RequestParam("url") String url) {
        SocialWxJsapiSignatureRespDTO signature = socialClientApi.createWxMpJsapiSignature(
                UserTypeEnum.MEMBER.getValue(), url);
        return success(AuthConvert.INSTANCE.convert(signature));
    }

}
