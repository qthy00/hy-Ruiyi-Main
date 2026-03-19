package cn.iocoder.yudao.module.activation.service.code;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.*;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeBatchDO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.module.activation.dal.dataobject.rule.ActivationRuleDO;
import cn.iocoder.yudao.module.activation.dal.mysql.code.ActivationCodeBatchMapper;
import cn.iocoder.yudao.module.activation.dal.mysql.code.ActivationCodeMapper;
import cn.iocoder.yudao.module.activation.enums.ActivationCodeStatusEnum;
import cn.iocoder.yudao.module.activation.service.rule.ActivationRuleService;
import cn.iocoder.yudao.module.activation.utils.ActivationCodeGenerator;
import cn.iocoder.yudao.module.pay.dal.dataobject.order.PayOrderDO;
import cn.iocoder.yudao.module.pay.enums.order.PayOrderStatusEnum;
import cn.iocoder.yudao.module.pay.service.order.PayOrderService;
import cn.iocoder.yudao.module.swap.api.order.SwapOrderApi;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateDTO;
import cn.iocoder.yudao.module.swap.api.order.dto.SwapOrderCreateRespDTO;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.activation.enums.ErrorCodeConstants.*;

/**
 * 激活码批次 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ActivationCodeBatchServiceImpl implements ActivationCodeBatchService {

    @Resource
    private ActivationCodeGenerator codeGenerator;

    @Resource
    private ActivationRuleService activationRuleService;

    @Resource
    private ActivationCodeBatchMapper codeBatchMapper;

    @Resource
    private ActivationCodeMapper codeMapper;

    @Resource
    private SwapOrderApi swapOrderApi;

    @Resource
    private PayOrderService payOrderService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivationCodeBatchCreateRespVO createCodeBatch(ActivationCodeBatchSaveReqVO reqVO, Long userId) {
        // 1. 校验规则是否存在且启用
        ActivationRuleDO rule = activationRuleService.getRule(reqVO.getRuleId());
        if (rule.getStatus() != 0) {
            throw exception(RULE_NOT_ACTIVE);
        }
        // 2. 计算生成数量并校验合理性
        int generateCount = rule.getGenerateCount() * reqVO.getQuantity();
        if (generateCount <= 0 || generateCount > 10000) { // 限制单次最大生成量，防止内存溢出
            throw exception(ACTIVATION_CODE_QUANTITY_ERROR);
        }
        // 3. 构建批次信息并保存
        ActivationCodeBatchDO batch = buildActivationCodeBatch(reqVO, rule, generateCount);
        codeBatchMapper.insert(batch);
        // 检验是否需要支付押金，若需要，则生成订单
        if (rule.getDepositRatio() > 0) {
            SwapOrderCreateDTO order = new SwapOrderCreateDTO();
            order.setUserId(userId).setItemId(rule.getId());
            order.setUserType(UserTypeEnum.ADMIN.getValue());
            order.setType(SwapOrderTypeEnum.ACTIVATION_DEPOSIT);
            order.setQuantity(reqVO.getQuantity());
            order.setRemark(reqVO.getName());
            SwapOrderCreateRespDTO orderResp = swapOrderApi.createOrder(order);
            return new ActivationCodeBatchCreateRespVO()
                    .setBatchId(batch.getId())
                    .setPayOrderId(orderResp.getPayOrderId());
        }

        // 4. 无需押金则直接生成唯一激活码（带重复校验）
        List<ActivationCodeDO> codes = generateUniqueActivationCodes(batch, rule, generateCount, userId);
        // 批量保存
        codeMapper.insertBatch(codes);
        // 返回
        return new ActivationCodeBatchCreateRespVO()
                .setBatchId(batch.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCode(ActivationCodeSaveReqVO reqVO) {

        ActivationCodeBatchDO batch = getCodeBatch(reqVO.getBatchId());
        // 已经生成过激活码了则不必重复生成
        List<ActivationCodeDO> existCodes = codeMapper.selectList(ActivationCodeDO::getBatchId, batch.getId());
        if (CollUtil.isNotEmpty(existCodes)) {
            return;
        }
        ActivationRuleDO rule = activationRuleService.getRule(batch.getRuleId());
        // 需要押金的情况下检查押金是否已支付
        if (rule.getDepositRatio() > 0) {
            PayOrderDO payOrder = payOrderService.getOrder(reqVO.getPayOrderId());
            if (!PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
                throw exception(ACTIVATION_PAY_ORDER_NOT_SUCCESS);
            }
        }

        // 4. 生成唯一激活码（带重复校验）
        List<ActivationCodeDO> codes = generateUniqueActivationCodes(batch, rule, batch.getQuantity(), reqVO.getUserId());
        // 批量保存
        codeMapper.insertBatch(codes);
    }

    /**
     * 构建激活码批次对象
     */
    private ActivationCodeBatchDO buildActivationCodeBatch(ActivationCodeBatchSaveReqVO reqVO,
                                                           ActivationRuleDO rule,
                                                           int generateCount) {
        ActivationCodeBatchDO batch = BeanUtils.toBean(reqVO, ActivationCodeBatchDO.class);
        batch.setId(IdUtils.getSnowflakeId());
        batch.setDataIds(rule.getDataIds());
        batch.setPrice(rule.getPrice());
        batch.setPurpose(rule.getPurpose());
        batch.setQuantity(generateCount);

        // 处理有效期
        LocalDateTime now = LocalDateTime.now();
        if (rule.getValidDays() != null && rule.getValidDays() > 0) {
            batch.setValidFrom(now);
            batch.setValidTo(now.plusDays(rule.getValidDays()));
        } else {
            batch.setValidFrom(rule.getValidFrom());
            batch.setValidTo(rule.getValidTo());
        }
        return batch;
    }

    /**
     * 生成唯一激活码列表（包含重复校验和重试机制）
     */
    private List<ActivationCodeDO> generateUniqueActivationCodes(ActivationCodeBatchDO batch,
                                                                 ActivationRuleDO rule,
                                                                 int generateCount,
                                                                 Long userId) {
        List<ActivationCodeDO> codes = new ArrayList<>(generateCount);
        Set<String> generatedCodes = new HashSet<>(generateCount);

        // 最多重试3次，避免无限循环
        int maxRetry = 6;
        int currentRetry = 0;

        while (generatedCodes.size() < generateCount && currentRetry < maxRetry) {
            // 计算还需要生成的数量
            int needCount = generateCount - generatedCodes.size();

            // 批量生成候选码
            List<String> candidateCodes = codeGenerator.generateUniqueCodes(needCount);

            // 筛选内存中未重复的码
            List<String> newCodes = candidateCodes.stream()
                    .filter(code -> !generatedCodes.contains(code))
                    .collect(Collectors.toList());

            if (newCodes.isEmpty()) {
                currentRetry++;
                continue;
            }

            // 检查数据库中是否已存在
            List<String> existCodes = codeMapper.selectExistsCodes(newCodes);

            // 筛选数据库中不存在的码
            List<String> validCodes = newCodes.stream()
                    .filter(code -> !existCodes.contains(code))
                    .toList();

            // 添加到结果集
            validCodes.forEach(code -> {
                generatedCodes.add(code);
                codes.add(buildActivationCodeDO(batch, rule, code, userId));
            });

            // 如果本次有效码不足，增加重试次数
            if (validCodes.size() < needCount) {
                currentRetry++;
            }
        }

        return codes;
    }

    /**
     * 构建单个激活码对象
     */
    private ActivationCodeDO buildActivationCodeDO(ActivationCodeBatchDO batch,
                                                   ActivationRuleDO rule,
                                                   String code,
                                                   Long userId) {
        ActivationCodeDO activationCode = new ActivationCodeDO();
        activationCode.setCode(code);
        activationCode.setBatchId(batch.getId());
        activationCode.setDataIds(rule.getDataIds());
        activationCode.setPurpose(rule.getPurpose());
        activationCode.setPrice(rule.getPrice());
        activationCode.setStatus(ActivationCodeStatusEnum.ISSUED);
        activationCode.setMerchantId(userId);
        activationCode.setExpireTime(batch.getValidTo());
        return activationCode;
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
        ActivationCodeBatchDO batchDO = codeBatchMapper.selectById(id);
        if (batchDO == null) {
            throw exception(ACTIVATION_CODE_BATCH_NOT_EXISTS);
        }
        return batchDO;
    }

    @Override
    public PageResult<ActivationCodeBatchDO> getCodeBatchPage(ActivationCodeBatchPageReqVO pageReqVO) {
        return codeBatchMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<ActivationCodeBatchRespVO> getCodeBatchPageList(ActivationCodeBatchPageReqVO pageReqVO) {
        PageResult<ActivationCodeBatchDO> pageResult = codeBatchMapper.selectPage(pageReqVO);
        List<ActivationCodeBatchDO> batchList = pageResult.getList();
        // 处理空列表，直接返回空结果（避免后续空判断）
        if (CollUtil.isEmpty(batchList)) {
            return new PageResult<>(new ArrayList<>(), pageResult.getTotal());
        }

        // 1. 按purpose分组，收集去重的dataIds
        Map<String, Set<Long>> purposeToDataIdsMap  = pageResult.getList().stream()
                .collect(Collectors.groupingBy(
                        ActivationCodeBatchDO::getPurpose,
                        Collectors.flatMapping(code -> code.getDataIds().stream(),
                                Collectors.toSet())));


        // 2. 批量查询所有dataId对应的名称（按purpose分组查询）
        Map<Long, String> dataIdToNameMap  = activationRuleService.handleDataNames4Map(purposeToDataIdsMap);
        // 3. 转换为VO列表
        List<ActivationCodeBatchRespVO> respVO = batchList.stream()
                .map(item -> {
                    ActivationCodeBatchRespVO vo = BeanUtils.toBean(item, ActivationCodeBatchRespVO.class);
                    // 收集当前item所有dataId对应的名称
                    List<String> dataNameList = item.getDataIds().stream()
                            .map(dataIdToNameMap::get)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                    vo.setDataNames(dataNameList);
                    return vo;
                }).toList();

        return new PageResult<>(respVO, pageResult.getTotal());
    }


}