package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.number.MoneyUtils;
import cn.iocoder.yudao.module.pay.api.transfer.PayTransferApi;
import cn.iocoder.yudao.module.pay.api.transfer.dto.PayTransferCreateReqDTO;
import cn.iocoder.yudao.module.pay.api.transfer.dto.PayTransferRespDTO;
import cn.iocoder.yudao.module.pay.api.wallet.PayWalletApi;
import cn.iocoder.yudao.module.pay.api.wallet.dto.PayWalletAddBalanceReqDTO;
import cn.iocoder.yudao.module.pay.enums.transfer.PayTransferStatusEnum;
import cn.iocoder.yudao.module.pay.enums.transfer.PayTransferTypeEnum;
import cn.iocoder.yudao.module.pay.enums.wallet.PayWalletBizTypeEnum;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawSaveReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.withdraw.AppAffiliateWithdrawCreateReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawStatusEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawTypeEnum;
import cn.iocoder.yudao.module.swap.framework.order.config.SwapOrderProperties;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateWithdrawSummaryRespBO;
import cn.iocoder.yudao.module.swap.service.config.SwapConfigService;
import cn.iocoder.yudao.module.system.api.social.SocialUserApi;
import cn.iocoder.yudao.module.system.api.social.dto.SocialUserRespDTO;
import cn.iocoder.yudao.module.system.enums.social.SocialTypeEnum;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateWithdrawDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.affiliate.SwapAffiliateWithdrawMapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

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
    private SocialUserApi socialUserApi;

    @Resource
    private SwapOrderProperties swpOrderProperties;

    @Resource
    private Validator validator;

    @Override
    public Long createAffiliateWithdraw(SwapAffiliateWithdrawSaveReqVO createReqVO) {
        // 插入
        SwapAffiliateWithdrawDO affiliateWithdraw = BeanUtils.toBean(createReqVO, SwapAffiliateWithdrawDO.class);
        affiliateWithdrawMapper.insert(affiliateWithdraw);
        // 返回
        return affiliateWithdraw.getId();
    }

    @Override
    public void updateAffiliateWithdraw(SwapAffiliateWithdrawSaveReqVO updateReqVO) {
        // 校验存在
        validateAffiliateWithdrawExists(updateReqVO.getId());
        // 更新
        SwapAffiliateWithdrawDO updateObj = BeanUtils.toBean(updateReqVO, SwapAffiliateWithdrawDO.class);
        affiliateWithdrawMapper.updateById(updateObj);
    }

    @Override
    public void deleteAffiliateWithdraw(Long id) {
        // 校验存在
        validateAffiliateWithdrawExists(id);
        // 删除
        affiliateWithdrawMapper.deleteById(id);
    }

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
    public void auditBrokerageWithdraw(Long id, AffiliateWithdrawStatusEnum status, String auditReason, String userIp) {
        // 1.1 校验存在
        SwapAffiliateWithdrawDO withdraw = validateAffiliateWithdrawExists(id);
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
        SwapAffiliateWithdrawDO withdraw = validateAffiliateWithdrawExists(id);
        PayTransferRespDTO transfer = payTransferApi.getTransfer(payTransferId);
        if (PayTransferStatusEnum.isSuccess(transfer.getStatus())) {
            withdraw.setStatus(AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS.getStatus());
        } else if (PayTransferStatusEnum.isPendingStatus(transfer.getStatus())) {
            withdraw.setStatus(AffiliateWithdrawStatusEnum.AUDIT_SUCCESS.getStatus());
        } else {
            withdraw.setStatus(AffiliateWithdrawStatusEnum.WITHDRAW_FAIL.getStatus());
            // 3.2 驳回时需要退还用户佣金
            affiliateRecordService.addBrokerage(withdraw.getUserId(), withdraw.getSiteId(), AffiliateRecordBizTypeEnum.WITHDRAW_REJECT,
                    String.valueOf(withdraw.getId()), withdraw.getPrice(), AffiliateRecordBizTypeEnum.WITHDRAW_REJECT.getTitle());
        }
        affiliateWithdrawMapper.updateById(withdraw);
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
        // 1.1 钱包
        if (AffiliateWithdrawTypeEnum.WALLET.getType().equals(withdraw.getType())) {
            payWalletApi.addWalletBalance(new PayWalletAddBalanceReqDTO()
                    .setUserId(withdraw.getUserId())
                    .setUserType(UserTypeEnum.MEMBER.getValue())
                    .setBizType(PayWalletBizTypeEnum.BROKERAGE_WITHDRAW.getType())
                    .setBizId(withdraw.getId().toString())
                    .setPrice(withdraw.getPrice()));
            // 1.2 微信 API
        } else if (AffiliateWithdrawTypeEnum.WECHAT_API.getType().equals(withdraw.getType())) {
            // TODO 这里，要加个转账单号的记录；另外，调用 API 转账，是立马成功，还是有延迟的哈？
            Long payTransferId = createPayTransfer(withdraw);
            // 1.3 剩余类型，都是手动打款，所以不处理
        } else {
            // TODO 可优化：未来可以考虑，接入支付宝、银联等 API 转账，实现自动打款
            log.info("[auditBrokerageWithdrawSuccess][withdraw({}) 类型({}) 手动打款，无需处理]", withdraw.getId(), withdraw.getType());
        }

        // 2. 非支付 API，则直接体现成功
        if (!AffiliateWithdrawTypeEnum.isApi(withdraw.getType())) {
            affiliateWithdrawMapper.updateByIdAndStatus(withdraw.getId(), AffiliateWithdrawStatusEnum.AUDIT_SUCCESS.getStatus(),
                    new SwapAffiliateWithdrawDO().setStatus(AffiliateWithdrawStatusEnum.WITHDRAW_SUCCESS.getStatus()));
        }
    }

    private Long createPayTransfer(SwapAffiliateWithdrawDO withdraw) {
        // 1.1 获取微信 openid
        SocialUserRespDTO socialUser = socialUserApi.getSocialUserByUserId(
                UserTypeEnum.MEMBER.getValue(), withdraw.getUserId(), SocialTypeEnum.WECHAT_MINI_APP.getType());
        // TODO：这里，需要校验非空。如果空的话，要有业务异常哈；
        // 1.2 构建请求
        PayTransferCreateReqDTO payTransferCreateReqDTO = new PayTransferCreateReqDTO()
                .setAppKey(swpOrderProperties.getPayAppKey())
                .setChannelCode("wx_lite").setType(PayTransferTypeEnum.WX_BALANCE.getType())
                .setMerchantTransferId(withdraw.getId().toString())
                .setPrice(withdraw.getPrice())
                .setSubject("佣金提现")
                .setOpenid(socialUser.getOpenid()).setUserIp(getClientIP());
        // 2. 发起请求
        return payTransferApi.createTransfer(payTransferCreateReqDTO);
    }

}