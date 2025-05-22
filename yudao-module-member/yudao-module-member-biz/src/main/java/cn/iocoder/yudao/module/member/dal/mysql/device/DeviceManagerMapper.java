package cn.iocoder.yudao.module.member.dal.mysql.device;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.device.DeviceManagerDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.device.vo.*;

/**
 * 用户登录设备 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface DeviceManagerMapper extends BaseMapperX<DeviceManagerDO> {

    default PageResult<DeviceManagerDO> selectPage(DeviceManagerPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DeviceManagerDO>()
                .eqIfPresent(DeviceManagerDO::getUserId, reqVO.getUserId())
                .eqIfPresent(DeviceManagerDO::getDeviceId, reqVO.getDeviceId())
                .eqIfPresent(DeviceManagerDO::getUserAgent, reqVO.getUserAgent())
                .eqIfPresent(DeviceManagerDO::getOs, reqVO.getOs())
                .eqIfPresent(DeviceManagerDO::getBrowser, reqVO.getBrowser())
                .eqIfPresent(DeviceManagerDO::getIp, reqVO.getIp())
                .eqIfPresent(DeviceManagerDO::getTrusted, reqVO.getTrusted())
                .betweenIfPresent(DeviceManagerDO::getLoginTime, reqVO.getLoginTime())
                .betweenIfPresent(DeviceManagerDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DeviceManagerDO::getId));
    }

}