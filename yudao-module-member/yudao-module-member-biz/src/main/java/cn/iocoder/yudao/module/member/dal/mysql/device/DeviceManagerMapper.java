package cn.iocoder.yudao.module.member.dal.mysql.device;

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
                .eqIfPresent(DeviceManagerDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(DeviceManagerDO::getUserAgent, reqVO.getUserAgent())
                .likeIfPresent(DeviceManagerDO::getOs, reqVO.getOs())
                .likeIfPresent(DeviceManagerDO::getBrowser, reqVO.getBrowser())
                .eqIfPresent(DeviceManagerDO::getTrusted, reqVO.getTrusted())
                .neIfPresent(DeviceManagerDO::getDeviceId, reqVO.getDeviceId())
                .orderByDesc(DeviceManagerDO::getId));
    }

}