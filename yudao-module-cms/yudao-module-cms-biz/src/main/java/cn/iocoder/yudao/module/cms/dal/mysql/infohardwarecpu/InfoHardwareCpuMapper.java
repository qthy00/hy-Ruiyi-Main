package cn.iocoder.yudao.module.cms.dal.mysql.infohardwarecpu;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.infohardwarecpu.InfoHardwareCpuDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu.vo.*;

/**
 * CPU信息 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface InfoHardwareCpuMapper extends BaseMapperX<InfoHardwareCpuDO> {

    default PageResult<InfoHardwareCpuDO> selectPage(InfoHardwareCpuPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InfoHardwareCpuDO>()
                .eqIfPresent(InfoHardwareCpuDO::getDeviceId, reqVO.getDeviceId())
                .betweenIfPresent(InfoHardwareCpuDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(InfoHardwareCpuDO::getBrand, reqVO.getBrand())
                .eqIfPresent(InfoHardwareCpuDO::getSeries, reqVO.getSeries())
                .betweenIfPresent(InfoHardwareCpuDO::getMarketTime, reqVO.getMarketTime())
                .leIfPresent(InfoHardwareCpuDO::getPrice, reqVO.getPrice())
                .geIfPresent(InfoHardwareCpuDO::getScore, reqVO.getScore())
                .geIfPresent(InfoHardwareCpuDO::getSScore, reqVO.getSScore())
                .geIfPresent(InfoHardwareCpuDO::getMScore, reqVO.getMScore())
                .leIfPresent(InfoHardwareCpuDO::getMinPrice, reqVO.getMinPrice())
                .leIfPresent(InfoHardwareCpuDO::getHMinPrice, reqVO.getHMinPrice())
                .geIfPresent(InfoHardwareCpuDO::getFrequency, reqVO.getFrequency())
                .geIfPresent(InfoHardwareCpuDO::getAFrequency, reqVO.getAFrequency())
                .geIfPresent(InfoHardwareCpuDO::getCoreNum, reqVO.getCoreNum())
                .geIfPresent(InfoHardwareCpuDO::getThreaNum, reqVO.getThreaNum())
                .eqIfPresent(InfoHardwareCpuDO::getCoreCode, reqVO.getCoreCode())
                .eqIfPresent(InfoHardwareCpuDO::getSlotType, reqVO.getSlotType())
                .eqIfPresent(InfoHardwareCpuDO::getProcess, reqVO.getProcess())
                .eqIfPresent(InfoHardwareCpuDO::getThread, reqVO.getThread())
                .eqIfPresent(InfoHardwareCpuDO::getVm, reqVO.getVm())
                .eqIfPresent(InfoHardwareCpuDO::getBit64, reqVO.getBit64())
                .orderByDesc(InfoHardwareCpuDO::getId));
    }

}