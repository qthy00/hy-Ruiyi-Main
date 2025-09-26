package cn.iocoder.yudao.module.activation.dal.mysql.log;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.activation.dal.dataobject.log.ActivationLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.activation.controller.admin.log.vo.*;

/**
 * 激活码操作日志 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ActivationLogMapper extends BaseMapperX<ActivationLogDO> {

    default PageResult<ActivationLogDO> selectPage(ActivationLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ActivationLogDO>()
                .eqIfPresent(ActivationLogDO::getCodeId, reqVO.getCodeId())
                .eqIfPresent(ActivationLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(ActivationLogDO::getToolId, reqVO.getToolId())
                .eqIfPresent(ActivationLogDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(ActivationLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(ActivationLogDO::getAction, reqVO.getAction())
                .eqIfPresent(ActivationLogDO::getActionDetail, reqVO.getActionDetail())
                .eqIfPresent(ActivationLogDO::getIp, reqVO.getIp())
                .betweenIfPresent(ActivationLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ActivationLogDO::getId));
    }

}