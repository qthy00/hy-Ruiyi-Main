package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.number.MoneyUtils;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordPageReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordStatusEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.UserAffiliateSummaryRespBO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateRecordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import cn.iocoder.yudao.module.swap.dal.mysql.affiliate.SwapAffiliateRecordMapper;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * 佣金记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapAffiliateRecordServiceImpl implements SwapAffiliateRecordService {

    @Resource
    private SwapAffiliateRecordMapper affiliateRecordMapper;

    @Resource
    private SwapAffiliateUserService affiliateUserService;


    @Override
    public SwapAffiliateRecordDO getAffiliateRecord(Integer id) {
        return affiliateRecordMapper.selectById(id);
    }

    @Override
    public PageResult<SwapAffiliateRecordDO> getAffiliateRecordPage(SwapAffiliateRecordPageReqVO pageReqVO) {
        return affiliateRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public Collection<UserAffiliateSummaryRespBO> getUserBrokerageSummaryListByUserId(Set<Long> userIds, Integer bizType, Integer status) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        return affiliateRecordMapper.selectCountAndSumPriceByUserIdInAndBizTypeAndStatus(userIds, bizType, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBrokerage(Long userId,
                             Long siteId,
                             AffiliateRecordBizTypeEnum bizType,
                             String bizId,
                             Integer brokeragePrice,
                             String title) {
        // 1. 校验佣金余额
        SwapAffiliateUserDO user = affiliateUserService.getAffiliateUser(userId);
        int balance = Optional.of(user)
                .map(SwapAffiliateUserDO::getBrokeragePrice).orElse(0);
        if (balance + brokeragePrice < 0) {
            throw exception(AFFILIATE_WITHDRAW_USER_BALANCE_NOT_ENOUGH, MoneyUtils.fenToYuanStr(balance));
        }

        // 2. 更新佣金余额
        boolean success = affiliateUserService.updateUserPrice(userId, brokeragePrice);
        if (!success) {
            // 失败时，则抛出异常。只会出现扣减佣金时，余额不足的情况
            throw exception(AFFILIATE_WITHDRAW_USER_BALANCE_NOT_ENOUGH, MoneyUtils.fenToYuanStr(balance));
        }

        // 3. 新增记录
        SwapAffiliateRecordDO record = new SwapAffiliateRecordDO()
                .setUserId(user.getId())
                .setSiteId(siteId)
                .setBizId(bizId)
                .setBizType(bizType.getType())
                .setStatus(AffiliateRecordStatusEnum.SETTLEMENT.getStatus())
                .setPrice(brokeragePrice)
                .setTotalPrice(user.getBrokeragePrice())
                .setTitle(title)
                .setDescription(StrUtil.format(bizType.getDescription(), MoneyUtils.fenToYuanStr(Math.abs(brokeragePrice))))
                .setFrozenDays(0);
        affiliateRecordMapper.insert(record);
    }

}