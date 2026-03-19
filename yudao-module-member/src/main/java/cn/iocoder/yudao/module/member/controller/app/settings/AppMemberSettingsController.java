package cn.iocoder.yudao.module.member.controller.app.settings;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.controller.admin.settings.vo.MemberSettingsRespVO;
import cn.iocoder.yudao.module.member.controller.admin.settings.vo.MemberSettingsSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.settings.MemberSettingsDO;
import cn.iocoder.yudao.module.member.service.settings.MemberSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - 会员设置配置")
@RestController
@RequestMapping("/member/settings")
@Validated
@RequiredArgsConstructor
public class AppMemberSettingsController {


    private final MemberSettingsService settingsService;

    @GetMapping
    @Operation(summary = "获得会员设置")
    public CommonResult<MemberSettingsRespVO> getSettings() {
        Long siteId = ServletUtils.getCurrentSite();
        MemberSettingsDO settings = settingsService.getSettingsByUserId(getLoginUserId(), siteId);
        return success(BeanUtils.toBean(settings, MemberSettingsRespVO.class));
    }

    @PostMapping
    @Operation(summary = "修改会员设置")
    public CommonResult<Boolean> saveSettings(@Valid @RequestBody MemberSettingsSaveReqVO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setUserId(getLoginUserId());
        reqVO.setSiteId(siteId);
        settingsService.updateSettings(reqVO);
        return success(true);
    }




}