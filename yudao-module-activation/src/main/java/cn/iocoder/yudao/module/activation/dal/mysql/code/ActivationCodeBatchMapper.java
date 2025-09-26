package cn.iocoder.yudao.module.activation.dal.mysql.code;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchPageReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeBatchDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 激活码批次 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ActivationCodeBatchMapper extends BaseMapperX<ActivationCodeBatchDO> {

    default PageResult<ActivationCodeBatchDO> selectPage(ActivationCodeBatchPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ActivationCodeBatchDO>()
                .likeIfPresent(ActivationCodeBatchDO::getName, reqVO.getName())
                .eqIfPresent(ActivationCodeBatchDO::getDescription, reqVO.getDescription())
                .eqIfPresent(ActivationCodeBatchDO::getQuantity, reqVO.getQuantity())
                .eqIfPresent(ActivationCodeBatchDO::getGeneratedQuantity, reqVO.getGeneratedQuantity())
                .eqIfPresent(ActivationCodeBatchDO::getSoldQuantity, reqVO.getSoldQuantity())
                .eqIfPresent(ActivationCodeBatchDO::getActivatedQuantity, reqVO.getActivatedQuantity())
                .eqIfPresent(ActivationCodeBatchDO::getPrice, reqVO.getPrice())
                .eqIfPresent(ActivationCodeBatchDO::getValidTo, reqVO.getValidTo())
                .eqIfPresent(ActivationCodeBatchDO::getValidFrom, reqVO.getValidFrom())
                .eqIfPresent(ActivationCodeBatchDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ActivationCodeBatchDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ActivationCodeBatchDO::getId));
    }

}