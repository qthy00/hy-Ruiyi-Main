package cn.iocoder.yudao.module.member.service.agreement;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.api.catalog.CmsCatalogApi;
import cn.iocoder.yudao.module.cms.api.catalog.dto.CmsCatalogDTO;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.member.controller.app.agreement.vo.AgreementRespVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.member.controller.admin.agreement.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.agreement.AgreementRecordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.agreement.AgreementRecordMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 用户签署协议记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class AgreementRecordServiceImpl implements AgreementRecordService {

    @Resource
    private AgreementRecordMapper agreementRecordMapper;

    @Resource
    private CmsCatalogApi catalogApi;

    @Resource
    private CmsContentApi contentApi;


    @Override
    public Long createAgreementRecord(AgreementRecordSaveReqVO createReqVO) {
        // 插入
        AgreementRecordDO agreementRecord = BeanUtils.toBean(createReqVO, AgreementRecordDO.class);
        agreementRecordMapper.insert(agreementRecord);
        // 返回
        return agreementRecord.getId();
    }

    @Override
    public void updateAgreementRecord(AgreementRecordSaveReqVO updateReqVO) {
        // 校验存在
        validateAgreementRecordExists(updateReqVO.getId());
        // 更新
        AgreementRecordDO updateObj = BeanUtils.toBean(updateReqVO, AgreementRecordDO.class);
        agreementRecordMapper.updateById(updateObj);
    }

    @Override
    public void deleteAgreementRecord(Long id) {
        // 校验存在
        validateAgreementRecordExists(id);
        // 删除
        agreementRecordMapper.deleteById(id);
    }

    private void validateAgreementRecordExists(Long id) {
        if (agreementRecordMapper.selectById(id) == null) {
            throw exception(MEMBER_AGREEMENT_RECORD_NOT_EXISTS);
        }
    }

    @Override
    public AgreementRecordDO getAgreementRecord(Long id) {
        AgreementRecordDO record = agreementRecordMapper.selectById(id);
        if(record == null){
            throw exception(MEMBER_AGREEMENT_RECORD_NOT_EXISTS);
        }
        return record;
    }

    @Override
    public PageResult<AgreementRecordDO> getAgreementRecordPage(AgreementRecordPageReqVO pageReqVO) {
        return agreementRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AgreementRecordDO> getAgreementRecordListByUserId(Long userId) {
        List<AgreementRecordDO> list = agreementRecordMapper.selectList(AgreementRecordDO::getUserId, userId);
        if (!list.isEmpty()) {
            return list;
        }

        // 没有数据则初始化数据
        CmsCatalogDTO catalog = catalogApi.getCatalogByAlias("system_agreements");
        if (catalog == null || catalog.getId() == null) {
            return Collections.emptyList();
        }
        List<CmsContentDTO> contentList = contentApi.getContentListByCatalogId(catalog.getId());
        if (CollUtil.isEmpty(contentList)) {
            return Collections.emptyList();
        }
        return contentList.stream()
                .map(content -> createAgreementRecord(userId, content))
                .peek(agreementRecordMapper::insert)
                .toList();
    }

    @Override
    public AgreementRespVO getAgreementDetail(Long id) {
        AgreementRecordDO record = getAgreementRecord(id);
        String article = contentApi.getContentArticle(record.getAgreementId());
        return new AgreementRespVO().setContent(article).setTitle(record.getAgreementTitle()).setSigned(record.getSigned());
    }

    @Override
    public void signedAgreement(Long id) {
        AgreementRecordDO record = getAgreementRecord(id);
        if(record.getSigned()){
            throw exception(MEMBER_AGREEMENT_RECORD_SIGNED);
        }
        record.setSigned(true);
        record.setIp(ServletUtils.getClientIP());
        record.setSignedTime(LocalDateTime.now());
        agreementRecordMapper.updateById(record);
    }

    private AgreementRecordDO createAgreementRecord(Long userId, CmsContentDTO content) {
        AgreementRecordDO agreementRecord = new AgreementRecordDO();
        agreementRecord.setId(IdUtils.getSnowflakeId());
        agreementRecord.setUserId(userId);
        agreementRecord.setAgreementId(content.getId());
        agreementRecord.setAgreementTitle(content.getTitle());
        agreementRecord.setVersion(content.getSubTitle());
        agreementRecord.setSigned(false);
        agreementRecord.setSignedTime(null);
        return agreementRecord;
    }
}