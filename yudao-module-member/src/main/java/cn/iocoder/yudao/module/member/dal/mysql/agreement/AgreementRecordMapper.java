package cn.iocoder.yudao.module.member.dal.mysql.agreement;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.agreement.AgreementRecordDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.member.controller.admin.agreement.vo.*;

/**
 * 用户签署协议记录 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface AgreementRecordMapper extends BaseMapperX<AgreementRecordDO> {

    default PageResult<AgreementRecordDO> selectPage(AgreementRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AgreementRecordDO>()
                .eqIfPresent(AgreementRecordDO::getUserId, reqVO.getUserId())
                .eqIfPresent(AgreementRecordDO::getAgreementId, reqVO.getAgreementId())
                .eqIfPresent(AgreementRecordDO::getAgreementTitle, reqVO.getAgreementTitle())
                .eqIfPresent(AgreementRecordDO::getSigned, reqVO.getSigned())
                .betweenIfPresent(AgreementRecordDO::getSignedTime, reqVO.getSignedTime())
                .eqIfPresent(AgreementRecordDO::getIp, reqVO.getIp())
                .betweenIfPresent(AgreementRecordDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(AgreementRecordDO::getId));
    }

}