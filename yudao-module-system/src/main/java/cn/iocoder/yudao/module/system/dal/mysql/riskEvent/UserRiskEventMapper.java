package cn.iocoder.yudao.module.system.dal.mysql.riskEvent;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.riskEvent.UserRiskEventDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.system.controller.admin.riskEvent.vo.*;

/**
 * 用户风险行为 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface UserRiskEventMapper extends BaseMapperX<UserRiskEventDO> {

    default PageResult<UserRiskEventDO> selectPage(UserRiskEventPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<UserRiskEventDO>()
                .eqIfPresent(UserRiskEventDO::getUserId, reqVO.getUserId())
                .eqIfPresent(UserRiskEventDO::getUserType, reqVO.getUserType())
                .eqIfPresent(UserRiskEventDO::getRiskType, reqVO.getRiskType())
                .eqIfPresent(UserRiskEventDO::getDescription, reqVO.getDescription())
                .eqIfPresent(UserRiskEventDO::getRiskLevel, reqVO.getRiskLevel())
                .eqIfPresent(UserRiskEventDO::getIp, reqVO.getIp())
                .eqIfPresent(UserRiskEventDO::getUserAgent, reqVO.getUserAgent())
                .betweenIfPresent(UserRiskEventDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(UserRiskEventDO::getId));
    }

}