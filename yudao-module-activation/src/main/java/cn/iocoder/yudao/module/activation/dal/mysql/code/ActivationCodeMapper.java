package cn.iocoder.yudao.module.activation.dal.mysql.code;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodePageReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 激活码主 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ActivationCodeMapper extends BaseMapperX<ActivationCodeDO> {

    default PageResult<ActivationCodeDO> selectPage(ActivationCodePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ActivationCodeDO>()
                .eqIfPresent(ActivationCodeDO::getBatchId, reqVO.getBatchId())
                .eqIfPresent(ActivationCodeDO::getCode, reqVO.getCode())
                .eqIfPresent(ActivationCodeDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ActivationCodeDO::getActivatedTime, reqVO.getActivatedTime())
                .eqIfPresent(ActivationCodeDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(ActivationCodeDO::getActivatedBy, reqVO.getActivatedBy())
                .eqIfPresent(ActivationCodeDO::getSalesChannel, reqVO.getSalesChannel())
                .eqIfPresent(ActivationCodeDO::getSoldPrice, reqVO.getSoldPrice())
                .betweenIfPresent(ActivationCodeDO::getSoldTime, reqVO.getSoldTime())
                .betweenIfPresent(ActivationCodeDO::getExpireTime, reqVO.getExpireTime())
                .betweenIfPresent(ActivationCodeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ActivationCodeDO::getId));
    }

}