package cn.iocoder.yudao.module.statistic.service.record;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.statistic.controller.admin.record.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.record.CmsAnswerRecordsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.statistic.dal.mysql.record.CmsAnswerRecordsMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.*;

/**
 * 用户答题记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsAnswerRecordsServiceImpl implements CmsAnswerRecordsService {

    @Resource
    private CmsAnswerRecordsMapper cmsAnswerRecordsMapper;

    @Override
    public Long createCmsAnswerRecords(CmsAnswerRecordsSaveReqVO createReqVO) {
        // 插入
        CmsAnswerRecordsDO cmsAnswerRecords = BeanUtils.toBean(createReqVO, CmsAnswerRecordsDO.class);
        cmsAnswerRecordsMapper.insert(cmsAnswerRecords);
        // 返回
        return cmsAnswerRecords.getId();
    }

    @Override
    public void updateCmsAnswerRecords(CmsAnswerRecordsSaveReqVO updateReqVO) {
        // 校验存在
        validateCmsAnswerRecordsExists(updateReqVO.getId());
        // 更新
        CmsAnswerRecordsDO updateObj = BeanUtils.toBean(updateReqVO, CmsAnswerRecordsDO.class);
        cmsAnswerRecordsMapper.updateById(updateObj);
    }

    @Override
    public void deleteCmsAnswerRecords(Long id) {
        // 校验存在
        validateCmsAnswerRecordsExists(id);
        // 删除
        cmsAnswerRecordsMapper.deleteById(id);
    }

    private void validateCmsAnswerRecordsExists(Long id) {
        if (cmsAnswerRecordsMapper.selectById(id) == null) {
            throw exception(CMS_ANSWER_RECORDS_NOT_EXISTS);
        }
    }

    @Override
    public CmsAnswerRecordsDO getCmsAnswerRecords(Long id) {
        return cmsAnswerRecordsMapper.selectById(id);
    }

    @Override
    public PageResult<CmsAnswerRecordsDO> getCmsAnswerRecordsPage(CmsAnswerRecordsPageReqVO pageReqVO) {
        return cmsAnswerRecordsMapper.selectPage(pageReqVO);
    }

}