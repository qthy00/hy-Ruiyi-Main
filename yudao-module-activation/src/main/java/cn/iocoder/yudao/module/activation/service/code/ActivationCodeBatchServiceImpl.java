package cn.iocoder.yudao.module.activation.service.code;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.RandomUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchPageReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeBatchSaveReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeBatchDO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.module.activation.dal.dataobject.rule.ActivationRuleDO;
import cn.iocoder.yudao.module.activation.dal.mysql.code.ActivationCodeBatchMapper;
import cn.iocoder.yudao.module.activation.dal.mysql.code.ActivationCodeMapper;
import cn.iocoder.yudao.module.activation.enums.ActivationCodeStatusEnum;
import cn.iocoder.yudao.module.activation.service.rule.ActivationRuleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.activation.enums.ErrorCodeConstants.ACTIVATION_CODE_BATCH_NOT_EXISTS;
import static cn.iocoder.yudao.module.activation.enums.ErrorCodeConstants.RULE_NOT_ACTIVE;

/**
 * 激活码批次 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ActivationCodeBatchServiceImpl implements ActivationCodeBatchService {

    @Resource
    private ActivationRuleService activationRuleService;

    @Resource
    private ActivationCodeBatchMapper codeBatchMapper;

    @Resource
    private ActivationCodeMapper codeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCodeBatch(ActivationCodeBatchSaveReqVO reqVO, Long userId) {
        // 校验规则是否存在且启用
        ActivationRuleDO rule = activationRuleService.getRule(reqVO.getRuleId());
        if (rule.getStatus() != 0) {
            throw exception(RULE_NOT_ACTIVE);
        }
        // 2. 插入批次
        int generateCount = rule.getGenerateCount() * reqVO.getQuantity();
        ActivationCodeBatchDO batch = BeanUtils.toBean(reqVO, ActivationCodeBatchDO.class);
        batch.setId(IdUtils.getSnowflakeId());
        batch.setDataIds(rule.getDataIds());
        batch.setPrice(rule.getPrice());
        batch.setQuantity(generateCount);
        // 有效期：优先使用 rule 的 relative 时间，否则用 absolute
        LocalDateTime now = LocalDateTime.now();
        if (rule.getValidDays() != null && rule.getValidDays() > 0) {
            batch.setValidFrom(now);
            batch.setValidTo(now.plusDays(rule.getValidDays()));
        } else {
            batch.setValidFrom(rule.getValidFrom());
            batch.setValidTo(rule.getValidTo());
        }
        codeBatchMapper.insert(batch);

        // 3. 批量生成激活码
        List<ActivationCodeDO> codes = new ArrayList<>(generateCount);
        for (int i = 0; i < generateCount; i++) {
            ActivationCodeDO code = new ActivationCodeDO();

            // 生成随机激活码，格式：ACT-日期-随机字符串
            String randomCode = "ACT-" +
                    LocalDateTimeUtil.format(now, "yyyyMMdd") + "-" +
                    RandomUtil.randomString(8).toUpperCase();
            code.setCode(randomCode);
            code.setBatchId(batch.getId());
            code.setDataIds(rule.getDataIds());
            code.setStatus(ActivationCodeStatusEnum.UNISSUED);
            code.setMerchantId(userId);
            code.setExpireTime(batch.getValidTo());
            codes.add(code);
        }
        // 批量保存
        codeMapper.insertBatch(codes);
        // 返回
        return batch.getId();
    }

    @Override
    public void deleteCodeBatch(Long id) {
        // 校验存在
        validateCodeBatchExists(id);
        // 删除
        codeBatchMapper.deleteById(id);
    }

    @Override
        public void deleteCodeBatchListByIds(List<Long> ids) {
        // 删除
        codeBatchMapper.deleteByIds(ids);
        }


    private void validateCodeBatchExists(Long id) {
        if (codeBatchMapper.selectById(id) == null) {
            throw exception(ACTIVATION_CODE_BATCH_NOT_EXISTS);
        }
    }

    @Override
    public ActivationCodeBatchDO getCodeBatch(Long id) {
        return codeBatchMapper.selectById(id);
    }

    @Override
    public PageResult<ActivationCodeBatchDO> getCodeBatchPage(ActivationCodeBatchPageReqVO pageReqVO) {
        return codeBatchMapper.selectPage(pageReqVO);
    }

}