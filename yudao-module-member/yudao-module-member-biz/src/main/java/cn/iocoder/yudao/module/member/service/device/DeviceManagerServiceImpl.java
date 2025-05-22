package cn.iocoder.yudao.module.member.service.device;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.dal.dataobject.settings.MemberSettingsDO;
import cn.iocoder.yudao.module.member.service.settings.MemberSettingsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import cn.iocoder.yudao.module.member.controller.admin.device.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.device.DeviceManagerDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.device.DeviceManagerMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 用户登录设备 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class DeviceManagerServiceImpl implements DeviceManagerService {

    @Resource
    private DeviceManagerMapper deviceManagerMapper;

    @Resource
    private MemberSettingsService settingsService;


    @Override
    public void deleteDeviceManager(Long id) {
        // 校验存在
        validateDeviceManagerExists(id);
        // 删除
        deviceManagerMapper.deleteById(id);
    }

    private void validateDeviceManagerExists(Long id) {
        if (deviceManagerMapper.selectById(id) == null) {
            throw exception(DEVICE_MANAGER_NOT_EXISTS);
        }
    }

    @Override
    public DeviceManagerDO getDeviceManager(Long id) {
        return deviceManagerMapper.selectById(id);
    }

    @Override
    public PageResult<DeviceManagerDO> getDeviceManagerPage(DeviceManagerPageReqVO pageReqVO) {
        return deviceManagerMapper.selectPage(pageReqVO);
    }

    @Override
    public void recordDeviceInfo(Long userId) {
        if (userId == null) {
            return;
        }
        MemberSettingsDO settings = settingsService.getSettingsByUserId(userId);
        if (!settings.getDeviceManagement()) {
            return;
        }

        String userAgent = ServletUtils.getUserAgent();
        String ip = ServletUtils.getClientIP();
        String os = ServletUtils.getDeviceType(userAgent);
        String browser = ServletUtils.getBrowserType(userAgent);
        String deviceId = ServletUtils.getDeviceId();

        if(deviceId == null) return;

        DeviceManagerDO existing = deviceManagerMapper.selectOne(DeviceManagerDO::getDeviceId, deviceId,
                DeviceManagerDO::getUserId, userId);

        if (existing != null) {
            existing.setLoginTime(LocalDateTime.now());
            existing.setUserAgent(userAgent);
            existing.setIp(ip);
            deviceManagerMapper.updateById(existing);
        } else {
            DeviceManagerDO device  = new DeviceManagerDO();
            device.setId(IdUtils.getSnowflakeId());
            device.setUserId(userId);
            device.setDeviceId(deviceId);
            device.setUserAgent(userAgent);
            device.setIp(ip);
            device.setOs(os);
            device.setBrowser(browser);
            device.setUserAgent(userAgent);
            device.setLoginTime(LocalDateTime.now());
            device.setTrusted(false);
            deviceManagerMapper.insert(device);
        }
    }

    @Override
    public List<DeviceManagerDO> getDeviceByUserId(Long userId) {
        return deviceManagerMapper.selectList(DeviceManagerDO::getUserId, userId);
    }

}