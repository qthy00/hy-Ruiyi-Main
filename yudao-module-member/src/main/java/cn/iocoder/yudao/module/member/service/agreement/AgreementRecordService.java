package cn.iocoder.yudao.module.member.service.agreement;

import java.util.*;

import cn.iocoder.yudao.module.member.controller.app.agreement.vo.AgreementRespVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.agreement.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.agreement.AgreementRecordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 用户签署协议记录 Service 接口
 *
 * @author Lilia
 */
public interface AgreementRecordService {

    /**
     * 创建用户签署协议记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createAgreementRecord(@Valid AgreementRecordSaveReqVO createReqVO);

    /**
     * 更新用户签署协议记录
     *
     * @param updateReqVO 更新信息
     */
    void updateAgreementRecord(@Valid AgreementRecordSaveReqVO updateReqVO);

    /**
     * 删除用户签署协议记录
     *
     * @param id 编号
     */
    void deleteAgreementRecord(Long id);

    /**
     * 获得用户签署协议记录
     *
     * @param id 编号
     * @return 用户签署协议记录
     */
    AgreementRecordDO getAgreementRecord(Long id);

    /**
     * 获得用户签署协议记录分页
     *
     * @param pageReqVO 分页查询
     * @return 用户签署协议记录分页
     */
    PageResult<AgreementRecordDO> getAgreementRecordPage(AgreementRecordPageReqVO pageReqVO);

    List<AgreementRecordDO> getAgreementRecordListByUserId(Long userId);

    AgreementRespVO getAgreementDetail(Long id);

    void signedAgreement(Long id);
}