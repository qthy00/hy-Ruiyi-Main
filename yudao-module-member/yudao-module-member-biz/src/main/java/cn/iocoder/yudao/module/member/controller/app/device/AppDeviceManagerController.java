package cn.iocoder.yudao.module.member.controller.app.device;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.device.vo.DeviceManagerPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.device.vo.DeviceManagerRespVO;
import cn.iocoder.yudao.module.member.controller.admin.device.vo.DeviceManagerSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.device.DeviceManagerDO;
import cn.iocoder.yudao.module.member.service.device.DeviceManagerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户APP - 用户登录设备")
@RestController
@RequestMapping("/member/device-manager")
@Validated
public class AppDeviceManagerController {

    @Resource
    private DeviceManagerService deviceManagerService;


    @DeleteMapping("/delete")
    @Operation(summary = "删除用户登录设备")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<Boolean> deleteDeviceManager(@RequestParam("id") Long id) {
        deviceManagerService.deleteDeviceManager(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户登录设备")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<DeviceManagerRespVO> getDeviceManager(@RequestParam("id") Long id) {
        DeviceManagerDO deviceManager = deviceManagerService.getDeviceManager(id);
        return success(BeanUtils.toBean(deviceManager, DeviceManagerRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户登录设备分页")
    public CommonResult<PageResult<DeviceManagerRespVO>> getDeviceManagerPage(@Valid DeviceManagerPageReqVO pageReqVO) {
        PageResult<DeviceManagerDO> pageResult = deviceManagerService.getDeviceManagerPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DeviceManagerRespVO.class));
    }

}