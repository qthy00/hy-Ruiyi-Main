package cn.iocoder.yudao.module.activation.dal.mysql.code;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodePageReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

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
                .eqIfPresent(ActivationCodeDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ActivationCodeDO::getSoldTime, reqVO.getSoldTime())
                .orderByDesc(ActivationCodeDO::getId));
    }

    List<String> selectExistsCodes(@Param("codes") List<String> codes);

    void updateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);
}