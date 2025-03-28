package cn.iocoder.yudao.module.cms.member.controller.app;


import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.member.service.dynamicPage.*;
import cn.iocoder.yudao.module.cms.service.dynamicPage.DynamicsPageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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


@Tag(name = "用户APP - 会员个人中心")
@Slf4j
@RestController
@RequiredArgsConstructor
public class MemberAccountController {

    private final DynamicsPageService dynamicPageService;

    @GetMapping(AccountCentreDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员个人中心页")
    public void accountCentre(@PathVariable Long memberId,
                              @RequestParam(value = "type", required = false, defaultValue = "") String type,
                              @RequestParam("sid") Long siteId,
                              @RequestParam("pp") String publishPipeCode,
                              @RequestParam(value = "page", required = false, defaultValue = "1") @Min(1) Integer page,
                              @RequestParam(required = false, defaultValue = "false") Boolean preview,
                              HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        parameters.put("memberId", memberId.toString());

        this.dynamicPageService.generateDynamicPage(AccountCentreDynamicPageType.TYPE,
                siteId, publishPipeCode, preview, parameters, response);
    }

    @GetMapping(AccountLoginDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员登录页")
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
    public void memberResetPassword(@RequestParam("sid") Long siteId,
                                    @RequestParam("pp") String publishPipeCode,
                                    @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                    HttpServletResponse response) throws IOException {

        this.dynamicPageService.generateDynamicPage(AccountForgetPasswordDynamicPageType.TYPE,
                siteId, publishPipeCode, preview, ServletUtils.getParameters(), response);
    }


    @GetMapping(AccountSettingDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员设置页")
    public void accountSetting(@RequestParam Long sid,
                               @RequestParam String pp,
                               @RequestParam(required = false, defaultValue = "false") Boolean preview,
                               HttpServletResponse response) throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        Long userId = WebFrameworkUtils.getLoginUserId();
        parameters.put("memberId", userId.toString());

        this.dynamicPageService.generateDynamicPage(AccountSettingDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }

    @GetMapping(AccountPasswordDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员修改密码页")
    public void accountPassword(@RequestParam Long sid,
                                @RequestParam String pp,
                                @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        Long userId = WebFrameworkUtils.getLoginUserId();
        parameters.put("memberId", userId.toString());

        this.dynamicPageService.generateDynamicPage(AccountPasswordDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }


    @GetMapping(AccountBindEmailDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员绑定邮箱页")
    public void accountChangeEmail(@RequestParam Long sid,
                                   @RequestParam String pp,
                                   @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                   HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        Long userId = WebFrameworkUtils.getLoginUserId();
        parameters.put("memberId", userId.toString());

        this.dynamicPageService.generateDynamicPage(AccountBindEmailDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }


    @GetMapping(AccountContributeDynamicPageType.REQUEST_PATH)
    @Operation(summary = "会员投稿页")
    public void accountContribute(@RequestParam Long sid,
                                  @RequestParam String pp,
                                  @RequestParam(value = "cid", required = false) Long contentId,
                                  @RequestParam(required = false, defaultValue = "false") Boolean preview,
                                  HttpServletResponse response)
            throws IOException {

        Map<String, String> parameters = ServletUtils.getParameters();
        Long userId = WebFrameworkUtils.getLoginUserId();
        parameters.put("memberId", userId.toString());

        this.dynamicPageService.generateDynamicPage(AccountContributeDynamicPageType.TYPE,
                sid, pp, preview, parameters, response);
    }
}

