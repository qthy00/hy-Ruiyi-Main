package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.MoneyUtils;
import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.pay.api.transfer.PayTransferApi;
import cn.iocoder.yudao.module.pay.api.transfer.dto.PayTransferCreateReqDTO;
import cn.iocoder.yudao.module.pay.api.transfer.dto.PayTransferCreateRespDTO;
import cn.iocoder.yudao.module.pay.api.transfer.dto.PayTransferRespDTO;
import cn.iocoder.yudao.module.pay.api.wallet.PayWalletApi;
import cn.iocoder.yudao.module.pay.api.wallet.dto.PayWalletRespDTO;
import cn.iocoder.yudao.module.pay.enums.PayChannelEnum;
import cn.iocoder.yudao.module.pay.enums.transfer.PayTransferStatusEnum;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawPageReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.withdraw.AppAffiliateWithdrawCreateReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawStatusEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawTypeEnum;
import cn.iocoder.yudao.module.swap.framework.order.config.SwapOrderProperties;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateWithdrawSummaryRespBO;
import cn.iocoder.yudao.module.swap.service.config.SwapConfigService;
import com.google.common.base.Objects;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.lang.Assert;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateWithdrawDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.affiliate.SwapAffiliateWithdrawMapper;

import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.module.pay.enums.ErrorCodeConstants.PAY_TRANSFER_NOT_FOUND;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;
import static java.util.Arrays.asList;

/**
 * 佣金提现 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
public class SwapAffiliateWithdrawServiceImpl implements SwapAffiliateWithdrawService {

    @Resource
    private SwapAffiliateWithdrawMapper affiliateWithdrawMapper;

    @Resource
    private SwapAffiliateRecordService affiliateRecordService;

    @Resource
    private SwapConfigService swapConfigService;

    @Resource
    private PayWalletApi payWalletApi;

    @Resource
    private PayTransferApi payTransferApi;

    @Resource
    private SwapOrderProperties swpOrderProperties;

    @Resource
    private Validator validator;


    private SwapAffiliateWithdrawDO validateAffiliateWithdrawExists(Long id) {
        SwapAffiliateWithdrawDO withdrawDO = affiliateWithdrawMapper.selectById(id);
        if (withdrawDO == null) {
            throw exception(AFFILIATE_WITHDRAW_NOT_EXISTS);
        }
        return withdrawDO;
    }

    @Override
    public SwapAffiliateWithdrawDO getAffiliateWithdraw(Long id) {
        return affiliateWithdrawMapper.selectById(id);
    }

    @Override
    public PageResult<SwapAffiliateWithdrawDO> getAffiliateWithdrawPage(SwapAffiliateWithdrawPageReqVO pageReqVO) {
        return affiliateWithdrawMapper.selectPage(pageReqVO);
    }

    @Override
    public List<AffiliateWithdrawSummaryRespBO> getWithdrawSummaryListByUserId(Set<Long> userIds, Collection<AffiliateWithdrawStatusEnum> statuses) {
        if (CollUtil.isEmpty(userIds) || CollUtil.isEmpty(statuses)) {
            return Collections.emptyList();
        }
        return affiliateWithdrawMapper.selectCountAndSumPriceByUserIdAndStatus(userIds,
                convertSet(statuses, AffiliateWithdrawStatusEnum::getStatus));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditBrokerageWithdraw(Long id, AffiliateWithdrawStatusEnum status, String auditReason, String userIp) {
        // 1.1 校验存在
        SwapAffiliateWithdrawDO withdraw = validateAffiliateWithdrawExists(id);
        // 1.2 特殊：【重新转账】如果是提现失败，并且状态是审核中，那么更新状态为审核中，并且清空 transferErrorMsg
        if (AffiliateWithdrawStatusEnum.WITHDRAW_FAIL.getStatus().equals(withdraw.getStatus())) {
            int updateCount = affiliateWithdrawMapper.updateByIdAndStatus(id, withdraw.getStatus(),
                    new SwapAffiliateWithdrawDO().setStatus(AffiliateWithdrawStatusEnum.AUDITING.getStatus()).setTransferErrorMsg(""));
            if (updateCount == 0) {
                throw exception(AFFILIATE_WITHDRAW_STATUS_NOT_AUDITING);
            }
            withdraw.setStatus(AffiliateWithdrawStatusEnum.AUDITING.getStatus()).setTransferErrorMsg("");
        }

        // 1.2 校验状态为审核中
        if (ObjectUtil.notEqual(AffiliateWithdrawStatusEnum.AUDITING.getStatus(), withdraw.getStatus())) {
            throw exception(AFFILIATE_WITHDRAW_STATUS_NOT_AUDITING);
        }

        // 2. 更新状态
        int rows = affiliateWithdrawMapper.updateByIdAndStatus(id, AffiliateWithdrawStatusEnum.AUDITING.getStatus(),
                new SwapAffiliateWithdrawDO().setStatus(status.getStatus()).setAuditReason(auditReason).setAuditTime(LocalDateTime.now()));
        if (rows == 0) {
            throw exception(AFFILIATE_WITHDRAW_STATUS_NOT_AUDITING);
        }

        // 3.1 审批通过的后续处理
        if (AffiliateWithdrawStatusEnum.AUDIT_SUCCESS.equals(status)) {
            auditAffiliateWithdrawSuccess(withdraw);
            // 3.2 审批不通过的后续处理
        } else if (AffiliateWithdrawStatusEnum.AUDIT_FAIL.equals(status)) {
            affiliateRecordService.addBrokerage(withdraw.getUserId(), withdraw.getSiteId(), AffiliateRecordBizTypeEnum.WITHDRAW_REJECT,
                    String.valueOf(withdraw.getId()), withdraw.getPrice(), AffiliateRecordBizTypeEnum.WITHDRAW_REJECT.getTitle());
        } else {
            throw new IllegalArgumentException("不支持的提现状态：" + status);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBrokerageWithdrawTransferred(Long id, Long payTransferId) {
        // 1.1 校验提现单是否存在
        SwapAffiliateWithdrawDO withdraw = validateAffiliateWithdrawExists(id);
        // 1.2 校验提现单已经结束（成功或失败）
        if (ObjectUtils.equalsAny(withdraw.getStatus(), AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS.getStatus(),
                AffiliateWithdrawStatusEnum.WITHDRAW_FAIL.getStatus())) {
            // 特殊：转账单编号相同，直接返回，说明重复回调
            if (ObjectUtil.equal(withdraw.getPayTransferId(), payTransferId)) {
                log.warn("[updateBrokerageWithdrawTransferred][withdraw({}) 已结束，且转账单编号相同({})，直接返回]", withdraw, payTransferId);
                return;
            }
            // 异常：转账单编号不同，说明转账单编号错误
            log.error("[updateBrokerageWithdrawTransferred][withdraw({}) 转账单不匹配({})，请进行处理！]", withdraw, payTransferId);
            throw exception(AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_TRANSFER_ID_ERROR);
        }
        // 2. 校验转账单的合法性
        PayTransferRespDTO payTransfer = validateBrokerageTransferStatusCanUpdate(withdraw, payTransferId);
        // 3. 更新提现单状态
        Integer newStatus = PayTransferStatusEnum.isSuccess(payTransfer.getStatus()) ? AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS.getStatus() :
                PayTransferStatusEnum.isClosed(payTransfer.getStatus()) ? AffiliateWithdrawStatusEnum.WITHDRAW_FAIL.getStatus() : null;
        Assert.notNull(newStatus, "转账单状态({}) 不合法", payTransfer.getStatus());
        affiliateWithdrawMapper.updateByIdAndStatus(withdraw.getId(), withdraw.getStatus(),
                new SwapAffiliateWithdrawDO().setStatus(newStatus)
                        .setTransferTime(payTransfer.getSuccessTime())
                        .setTransferErrorMsg(payTransfer.getChannelErrorMsg()));

        if(java.util.Objects.equals(newStatus, AffiliateWithdrawStatusEnum.WITHDRAW_FAIL.getStatus())){
            // 3.2 TODO： 驳回时是否需要退还用户佣金？
            affiliateRecordService.addBrokerage(withdraw.getUserId(), withdraw.getSiteId(), AffiliateRecordBizTypeEnum.WITHDRAW_REJECT,
                    String.valueOf(withdraw.getId()), withdraw.getPrice(), AffiliateRecordBizTypeEnum.WITHDRAW_REJECT.getTitle());
        }
    }

    private PayTransferRespDTO validateBrokerageTransferStatusCanUpdate(SwapAffiliateWithdrawDO withdraw, Long payTransferId) {
        // 1. 校验转账单是否存在
        PayTransferRespDTO payTransfer = payTransferApi.getTransfer(payTransferId);
        if (payTransfer == null) {
            log.error("[validateBrokerageTransferStatusCanUpdate][withdraw({}) payTransfer({}) 不存在，请进行处理！]", withdraw.getId(), payTransferId);
            throw exception(PAY_TRANSFER_NOT_FOUND);
        }

        // 2.1 校验转账单已成功或关闭
        if (!PayTransferStatusEnum.isSuccessOrClosed(payTransfer.getStatus())) {
            log.error("[validateBrokerageTransferStatusCanUpdate][withdraw({}) payTransfer({}) 未结束，请进行处理！payTransfer 数据是：{}]",
                    withdraw.getId(), payTransferId, JsonUtils.toJsonString(payTransfer));
            throw exception(AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_TRANSFER_STATUS_NOT_SUCCESS_OR_CLOSED);
        }
        // 2.2 校验转账金额一致
        if (ObjectUtil.notEqual(payTransfer.getPrice(), withdraw.getPrice())) {
            log.error("[validateBrokerageTransferStatusCanUpdate][withdraw({}) payTransfer({}) 转账金额不匹配，请进行处理！withdraw 数据是：{}，payTransfer 数据是：{}]",
                    withdraw.getId(), payTransferId, JsonUtils.toJsonString(withdraw), JsonUtils.toJsonString(payTransfer));
            throw exception(AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_PRICE_NOT_MATCH);
        }
        // 2.3 校验转账订单匹配
        if (ObjectUtil.notEqual(payTransfer.getMerchantTransferId(), withdraw.getId().toString())) {
            log.error("[validateBrokerageTransferStatusCanUpdate][withdraw({}) 转账单不匹配({})，请进行处理！payTransfer 数据是：{}]",
                    withdraw.getId(), payTransferId, JsonUtils.toJsonString(payTransfer));
            throw exception(AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_MERCHANT_EXISTS);
        }
        // 2.4 校验转账渠道一致
        if (ObjectUtil.notEqual(payTransfer.getChannelCode(), withdraw.getTransferChannelCode())) {
            log.error("[validateBrokerageTransferStatusCanUpdate][withdraw({}) payTransfer({}) 转账渠道不匹配，请进行处理！withdraw 数据是：{}，payTransfer 数据是：{}]",
                    withdraw.getId(), payTransferId, JsonUtils.toJsonString(withdraw), JsonUtils.toJsonString(payTransfer));
            throw exception(AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_CHANNEL_NOT_MATCH);
        }
        return payTransfer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBrokerageWithdraw(@Valid AppAffiliateWithdrawCreateReqVO createReqVO) {
        // 1.1 校验提现金额
        SwapConfigDO tradeConfig = validateWithdrawPrice(createReqVO.getPrice(), createReqVO.getSiteId());
        // 1.2 校验提现参数
        createReqVO.validate(validator);
        // 2.1 计算手续费
        Integer feePrice = calculateFeePrice(createReqVO.getPrice(), tradeConfig.getBrokerageWithdrawFeePercent());
        // 2.2 创建佣金提现记录
        SwapAffiliateWithdrawDO withdraw = BeanUtils.toBean(createReqVO, SwapAffiliateWithdrawDO.class);
        withdraw.setFeePrice(feePrice);
        affiliateWithdrawMapper.insert(withdraw);
        // 3. 创建用户佣金记录
        // 注意，佣金是否充足，reduceBrokerage 已经进行校验
        affiliateRecordService.reduceBrokerage(createReqVO.getUserId(),
                createReqVO.getSiteId(), AffiliateRecordBizTypeEnum.WITHDRAW, String.valueOf(withdraw.getId()),
                createReqVO.getPrice(), AffiliateRecordBizTypeEnum.WITHDRAW.getTitle());
        return withdraw.getId();
    }

    @Override
    public Long getMonthWithdrawCountByUserId(Long userId, Long siteId) {
        List<AffiliateWithdrawStatusEnum> statuses = asList(AffiliateWithdrawStatusEnum.AUDIT_SUCCESS, AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS);
        Set<Integer> status = convertSet(statuses, AffiliateWithdrawStatusEnum::getStatus);
        return affiliateWithdrawMapper.getMonthWithdrawCountByUserId(userId, siteId, status);
    }

    /**
     * 计算提现手续费
     *
     * @param withdrawPrice 提现金额
     * @param percent       手续费百分比
     * @return 提现手续费
     */
    private Integer calculateFeePrice(Integer withdrawPrice, Integer percent) {
        Integer feePrice = 0;
        if (percent != null && percent > 0) {
            feePrice = MoneyUtils.calculateRatePrice(withdrawPrice, Double.valueOf(percent));
        }
        return feePrice;
    }

    /**
     * 校验提现金额要求
     *
     * @param withdrawPrice 提现金额
     * @return 分销配置
     */
    private SwapConfigDO validateWithdrawPrice(Integer withdrawPrice, Long siteId) {
        SwapConfigDO swapConfig = swapConfigService.getTradeConfig(siteId);
        if (swapConfig.getBrokerageWithdrawMinPrice() != null &&
                withdrawPrice < swapConfig.getBrokerageWithdrawMinPrice()) {
            throw exception(AFFILIATE_WITHDRAW_MIN_PRICE, MoneyUtils.fenToYuanStr(swapConfig.getBrokerageWithdrawMinPrice()));
        }
        return swapConfig;

    }

    private void auditAffiliateWithdrawSuccess(SwapAffiliateWithdrawDO withdraw) {
        // 情况一：通过 API 转账
        if (AffiliateWithdrawTypeEnum.isApi(withdraw.getType())) {
            createPayTransfer(withdraw);
            return;
        }

        // 情况二：非 API 转账（手动打款）
        affiliateWithdrawMapper.updateByIdAndStatus(withdraw.getId(), AffiliateWithdrawStatusEnum.AUDIT_SUCCESS.getStatus(),
                new SwapAffiliateWithdrawDO().setStatus(AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS.getStatus()));
    }

    private void createPayTransfer(SwapAffiliateWithdrawDO withdraw) {

        // 1.1 获取基础信息
        String userAccount = withdraw.getUserAccount();
        String userName = withdraw.getUserName();
        String channelCode = null;
        Map<String, String> channelExtras = null;
        if (com.google.common.base.Objects.equal(withdraw.getType(), AffiliateWithdrawTypeEnum.ALIPAY_API.getType())) {
            channelCode = PayChannelEnum.ALIPAY_PC.getCode();
        } else if (com.google.common.base.Objects.equal(withdraw.getType(), AffiliateWithdrawTypeEnum.WECHAT_API.getType())) {
            channelCode = withdraw.getTransferChannelCode();
            userAccount = withdraw.getUserAccount();
            // 特殊：微信需要有报备信息
            channelExtras = PayTransferCreateReqDTO.buildWeiXinChannelExtra1000("佣金提现", "佣金提现");
        } else if (Objects.equal(withdraw.getType(), AffiliateWithdrawTypeEnum.WALLET.getType())) {
            PayWalletRespDTO wallet = payWalletApi.getOrCreateWallet(withdraw.getUserId(), UserTypeEnum.MEMBER.getValue());
            Assert.notNull(wallet, "钱包不存在");
            channelCode = PayChannelEnum.WALLET.getCode();
            userAccount = wallet.getId().toString();
        }
        // 1.2 构建请求
        PayTransferCreateReqDTO transferReqDTO = new PayTransferCreateReqDTO()
                .setAppKey(swpOrderProperties.getPayAppKey()).setChannelCode(channelCode)
                .setMerchantTransferId(withdraw.getId().toString()).setSubject("佣金提现").setPrice(withdraw.getPrice())
                .setUserAccount(userAccount).setUserName(userName).setUserIp(getClientIP())
                .setUserId(withdraw.getUserId()).setUserType(UserTypeEnum.MEMBER.getValue()) // 用户信息
                .setChannelExtras(channelExtras);
        // 1.3 发起请求
        PayTransferCreateRespDTO transferRespDTO = payTransferApi.createTransfer(transferReqDTO);

        // 2. 更新提现记录
        affiliateWithdrawMapper.updateById(new SwapAffiliateWithdrawDO().setId(withdraw.getId())
                .setPayTransferId(transferRespDTO.getId()).setTransferChannelCode(channelCode));

    }

}