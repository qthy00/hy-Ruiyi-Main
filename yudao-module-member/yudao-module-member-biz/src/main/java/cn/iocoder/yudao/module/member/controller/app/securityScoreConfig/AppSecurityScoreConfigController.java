package cn.iocoder.yudao.module.member.controller.app.securityScoreConfig;

import cn.iocoder.yudao.module.member.service.securityScoreConfig.SecurityScoreConfigService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户APP - 账户安全等级分值配置")
@RestController
@RequestMapping("/member/security-score-config")
@Validated
public class AppSecurityScoreConfigController {

    @Resource
    private SecurityScoreConfigService securityScoreConfigService;



}