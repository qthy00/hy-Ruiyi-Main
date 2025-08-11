package cn.iocoder.yudao.module.member.controller.admin.device;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.member.controller.admin.device.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.device.DeviceManagerDO;
import cn.iocoder.yudao.module.member.service.device.DeviceManagerService;

@Tag(name = "管理后台 - 用户登录设备")
@RestController
@RequestMapping("/member/device-manager")
@Validated
public class DeviceManagerController {

    @Resource
    private DeviceManagerService deviceManagerService;

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户登录设备")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:device-manager:delete')")
    public CommonResult<Boolean> deleteDeviceManager(@RequestParam("id") Long id) {
        deviceManagerService.deleteDeviceManager(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户登录设备")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:device-manager:query')")
    public CommonResult<DeviceManagerRespVO> getDeviceManager(@RequestParam("id") Long id) {
        DeviceManagerDO deviceManager = deviceManagerService.getDeviceManager(id);
        return success(BeanUtils.toBean(deviceManager, DeviceManagerRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户登录设备分页")
    @PreAuthorize("@ss.hasPermission('member:device-manager:query')")
    public CommonResult<PageResult<DeviceManagerRespVO>> getDeviceManagerPage(@Valid DeviceManagerPageReqVO pageReqVO) {
        PageResult<DeviceManagerDO> pageResult = deviceManagerService.getDeviceManagerPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DeviceManagerRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户登录设备 Excel")
    @PreAuthorize("@ss.hasPermission('member:device-manager:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDeviceManagerExcel(@Valid DeviceManagerPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DeviceManagerDO> list = deviceManagerService.getDeviceManagerPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户登录设备.xls", "数据", DeviceManagerRespVO.class,
                        BeanUtils.toBean(list, DeviceManagerRespVO.class));
    }

}