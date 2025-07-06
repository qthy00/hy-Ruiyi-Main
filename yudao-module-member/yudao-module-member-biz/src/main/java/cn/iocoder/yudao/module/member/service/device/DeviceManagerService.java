package cn.iocoder.yudao.module.member.service.device;

import cn.iocoder.yudao.module.member.controller.admin.device.vo.*;
import cn.iocoder.yudao.module.member.controller.app.device.vo.TrustDeviceRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.device.DeviceManagerDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 用户登录设备 Service 接口
 *
 * @author Lilia
 */
public interface DeviceManagerService {


    /**
     * 删除用户登录设备
     *
     * @param id 编号
     */
    void deleteDeviceManager(Long id);

    /**
     * 获得用户登录设备
     *
     * @param id 编号
     * @return 用户登录设备
     */
    DeviceManagerDO getDeviceManager(Long id);

    /**
     * 获得用户登录设备分页
     *
     * @param pageReqVO 分页查询
     * @return 用户登录设备分页
     */
    PageResult<DeviceManagerDO> getDeviceManagerPage(DeviceManagerPageReqVO pageReqVO);

    void recordDeviceInfo(Long userId);

    List<DeviceManagerDO> getDeviceByUserId(Long userId);

    DeviceManagerDO getCurrentDevice(Long userId, String deviceId, Long siteId);

    void trustDevice(TrustDeviceRespVO reqVO);

    void deleteDeviceManagerAll(Long userId, String deviceId);
}