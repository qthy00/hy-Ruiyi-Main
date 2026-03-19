package cn.iocoder.yudao.module.member.controller.app.device;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.ip.core.utils.IPUtils;
import cn.iocoder.yudao.module.member.controller.admin.device.vo.DeviceManagerPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.device.vo.DeviceManagerRespVO;
import cn.iocoder.yudao.module.member.controller.app.device.vo.TrustDeviceRespVO;
import cn.iocoder.yudao.module.member.controller.app.securityScoreConfig.vo.RealNameRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.device.DeviceManagerDO;
import cn.iocoder.yudao.module.member.service.device.DeviceManagerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "用户APP - 用户登录设备")
@RestController
@RequestMapping("/member/device-manager")
@Validated
public class AppDeviceManagerController {

    @Resource
    private DeviceManagerService deviceManagerService;


    @GetMapping("/delete")
    @Operation(summary = "删除用户登录设备")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<Boolean> deleteDeviceManager(@RequestParam("id") Long id) {
        deviceManagerService.deleteDeviceManager(id);
        return success(true);
    }

    @GetMapping("/delete-all")
    @Operation(summary = "删除除当前设备以外的所有登录设备")
    public CommonResult<Boolean> deleteDeviceManager() {
        String deviceId = ServletUtils.getDeviceId();
        Long userId = getLoginUserId();
        deviceManagerService.deleteDeviceManagerAll(userId, deviceId );
        return success(true);
    }

    @PostMapping("/trust")
    @Operation(summary = "信任设备")
    public CommonResult<Boolean> trustDevice(@RequestBody @Valid TrustDeviceRespVO reqVO) {
        deviceManagerService.trustDevice(reqVO);
        return success(true);
    }


    @GetMapping("/current")
    @Operation(summary = "获得当前登录设备")
    public CommonResult<DeviceManagerRespVO> getCurrentDevice() {
        String deviceId = ServletUtils.getDeviceId();
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        DeviceManagerDO currentDevice = deviceManagerService.getCurrentDevice(userId, deviceId, siteId);
        if(currentDevice == null) return success(null);

        DeviceManagerRespVO bean = BeanUtils.toBean(currentDevice, DeviceManagerRespVO.class);
        bean.setArea(IPUtils.getArea(bean.getIp()).getName());
        bean.setIcon(convertIcon(bean.getOs()));

        return success(bean);
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户登录设备分页")
    public CommonResult<PageResult<DeviceManagerRespVO>> getDeviceManagerPage(@Valid DeviceManagerPageReqVO pageReqVO) {
        String deviceId = ServletUtils.getDeviceId();
        Long userId = getLoginUserId();
        if (!IdUtils.validate(userId)) {
            return success(PageResult.empty());
        }
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        pageReqVO.setUserId(userId);
        pageReqVO.setDeviceId(deviceId);
        PageResult<DeviceManagerDO> pageResult = deviceManagerService.getDeviceManagerPage(pageReqVO);
        if (pageResult.getList().isEmpty()) {
            return success(PageResult.empty());
        }
        PageResult<DeviceManagerRespVO> result = BeanUtils.toBean(pageResult, DeviceManagerRespVO.class);
        List<DeviceManagerRespVO> list = result.getList();
        list.forEach(adv -> {
            adv.setArea(IPUtils.getArea(adv.getIp()).getName());
            adv.setIcon(convertIcon(adv.getOs()));
        });

        return success(new PageResult<>(list, result.getTotal()));
    }

    private String convertIcon(String os) {
        Map<String, String> map = Map.of("Windows", "fa-solid fa-desktop",
                "Android", "fa fa-mobile-android",
                "Mac OS X", "fa-solid fa-laptop",
                "iOS", "fa-solid fa-mobile-screen-button");
        return map.get(os);
    }


}