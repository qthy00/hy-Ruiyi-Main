package cn.iocoder.yudao.module.member.controller.app.securityScoreConfig;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo.AppSecurityScoreRespVO;
import cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo.MemberSecurityInfo;
import cn.iocoder.yudao.module.member.dal.dataobject.settings.MemberSettingsDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.service.securityScoreConfig.SecurityScoreService;
import cn.iocoder.yudao.module.member.service.settings.MemberSettingsService;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "用户APP - 账户安全等级分值配置")
@RestController
@RequestMapping("/member/security")
@Validated
public class AppSecurityScoreConfigController {

    @Resource
    private SecurityScoreService scoreService;

    @Resource
    private MemberUserService memberUserService;

    @Resource
    private MemberSettingsService memberSettingsService;

    @GetMapping("/score")
    @Operation(summary = "获取账户安全等级得分")
    public CommonResult<AppSecurityScoreRespVO> getSecurityScore() {
        Long userId = getLoginUserId();
        if (!IdUtils.validate(userId)) {
            return success(null);
        }
        MemberUserDO user = memberUserService.getUser(userId);
        if(user == null){
            return success(null);
        }

        MemberSettingsDO settings = memberSettingsService.getSettingsByUserId(userId);

        MemberSecurityInfo info = new MemberSecurityInfo();
        info.setUserId(userId);
        info.setEmail(user.getEmail());
        info.setMobile(user.getMobile());
        info.setName(user.getName());
        info.setPassword(user.getPassword());
        info.setDeviceManagement(settings.getDeviceManagement());
        info.setSecurityNotify(settings.getSecurityNotify());

        return success(scoreService.calculateDetailedSecurityScore(info));
    }

}