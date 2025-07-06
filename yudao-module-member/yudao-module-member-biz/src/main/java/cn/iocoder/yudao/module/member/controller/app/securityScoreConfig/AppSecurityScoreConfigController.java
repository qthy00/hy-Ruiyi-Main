package cn.iocoder.yudao.module.member.controller.app.securityScoreConfig;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo.AppSecurityScoreRespVO;
import cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo.MemberSecurityInfo;
import cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo.RealNameRespVO;
import cn.iocoder.yudao.module.member.controller.app.user.vo.AppMemberUserUpdateReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.settings.MemberSettingsDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.service.realname.AliRealNameService;
import cn.iocoder.yudao.module.member.service.securityScoreConfig.SecurityScoreService;
import cn.iocoder.yudao.module.member.service.settings.MemberSettingsService;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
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

    @Resource
    private AliRealNameService aliRealNameService;

    @GetMapping("/score")
    @Operation(summary = "获取账户安全等级得分")
    public CommonResult<AppSecurityScoreRespVO> getSecurityScore() {
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        if (!IdUtils.validate(userId)) {
            return success(null);
        }
        MemberUserDO user = memberUserService.getUser(userId);
        if(user == null){
            return success(null);
        }

        MemberSettingsDO settings = memberSettingsService.getSettingsByUserId(userId, siteId);

        MemberSecurityInfo info = new MemberSecurityInfo();
        info.setUserId(userId);
        info.setEmail(user.getEmail());
        info.setMobile(user.getMobile());
        info.setName(user.getName());
        info.setPassword(user.getPassword());
        info.setDeviceManagement(settings.getDeviceManagement() != null && settings.getDeviceManagement());
        info.setSecurityNotify(settings.getSecurityNotify()  != null && settings.getSecurityNotify());
        info.setTwoFactor(settings.getTwoFactor() != null && settings.getTwoFactor());


        return success(scoreService.calculateDetailedSecurityScore(info));
    }


    @PostMapping("/verify")
    @Operation(summary = "实名认证")
    public CommonResult<String> verifyRealName(@RequestBody @Valid RealNameRespVO reqVO) throws Exception {
        Long userId = getLoginUserId();
        if (!IdUtils.validate(userId)) {
            return success(null);
        }
        MemberUserDO user = memberUserService.getUser(userId);
        if(user == null){
            return error(101-111, "用户不存在，无法进行认证");
        }

        if(StringUtils.isNotEmpty(user.getName())){
            return error(101-111, "您已完成认证，无需再次认证");
        }

        boolean result = aliRealNameService.verify(reqVO.getName(), reqVO.getIdCard());
        if (result) {
            AppMemberUserUpdateReqVO dto = new AppMemberUserUpdateReqVO()
                    .setName(reqVO.getName())
                    .setIdentification(reqVO.getIdCard());
            memberUserService.updateUser(getLoginUserId(), dto);
            return success("实名认证成功");
        } else {
            return error(101-111, "实名认证失败");
        }
    }

}