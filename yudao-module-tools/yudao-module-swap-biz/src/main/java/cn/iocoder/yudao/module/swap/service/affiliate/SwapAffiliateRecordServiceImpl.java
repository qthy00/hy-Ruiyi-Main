package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.number.MoneyUtils;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordPageReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateProductPriceRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordStatusEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.UserAffiliateSummaryRespBO;
import cn.iocoder.yudao.module.swap.service.config.SwapConfigService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateRecordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import cn.iocoder.yudao.module.swap.dal.mysql.affiliate.SwapAffiliateRecordMapper;

import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.getMaxValue;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.getMinValue;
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

    @Resource
    private SwapConfigService swapConfigService;

    @Resource
    private CmsContentApi cmsContentApi;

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

    @Override
    public AppAffiliateProductPriceRespVO calculateProductBrokeragePrice(Long userId, Long siteId, Long spuId) {
        // 1. 构建默认的返回值
        AppAffiliateProductPriceRespVO respVO = new AppAffiliateProductPriceRespVO()
                .setEnabled(false)
                .setBrokerageMinPrice(0)
                .setBrokerageMaxPrice(0);

        // 2.1 校验分销功能是否开启
        SwapConfigDO swapConfig = swapConfigService.getTradeConfig(siteId);
        if (swapConfig == null || BooleanUtil.isFalse(swapConfig.getBrokerageEnabled())) {
            return respVO;
        }
        // 2.2 校验用户是否有分销资格
        respVO.setEnabled(affiliateUserService.getUserAffiliateEnabled(userId, siteId));
        if (BooleanUtil.isFalse(respVO.getEnabled())) {
            return respVO;
        }
        // 2.3 校验商品是否存在
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(spuId);
        if (tool == null) {
            return respVO;
        }

        // 3.1 商品单独分佣模式
        Integer fixedMinPrice = 0;
        Integer fixedMaxPrice = 0;
        Integer spuMinPrice = 0;
        Integer spuMaxPrice = 0;

        if (BooleanUtil.isTrue(tool.getAffiliateType())) {
            fixedMinPrice = ObjectUtil.defaultIfNull(tool.getFirstAffiliatePrice(), 0);
        //    fixedMaxPrice = getMaxValue(skuList, ProductSkuRespDTO::getFirstBrokeragePrice);
        //    // 3.2 全局分佣模式（根据商品价格比例计算）
        } else {
            spuMinPrice = ObjectUtil.defaultIfNull(tool.getPrice(), 0);
        //    spuMaxPrice = getMaxValue(skuList, ProductSkuRespDTO::getPrice);
        }
        respVO.setBrokerageMinPrice(calculatePrice(spuMinPrice, swapConfig.getBrokerageFirstPercent(), fixedMinPrice));
        //respVO.setBrokerageMaxPrice(calculatePrice(spuMaxPrice, tradeConfig.getBrokerageFirstPercent(), fixedMaxPrice));
        return respVO;
    }

    @Override
    public Integer getSummaryPriceByUserId(Long userId, Long siteId,
                                           AffiliateRecordBizTypeEnum bizType,
                                           AffiliateRecordStatusEnum status,
                                           LocalDateTime beginTime,
                                           LocalDateTime endTime) {
        return affiliateRecordMapper.selectSummaryPriceByUserIdAndBizTypeAndCreateTimeBetween(userId, siteId,
                bizType.getType(), status.getStatus(), beginTime, endTime);
    }

    /**
     * 计算佣金
     *
     * @param basePrice  佣金基数
     * @param percent    佣金比例
     * @param fixedPrice 固定佣金
     * @return 佣金
     */
    int calculatePrice(Integer basePrice, Integer percent, Integer fixedPrice) {
        // 1. 优先使用固定佣金
        if (fixedPrice != null && fixedPrice > 0) {
            return ObjectUtil.defaultIfNull(fixedPrice, 0);
        }
        // 2. 根据比例计算佣金
        if (basePrice != null && basePrice > 0 && percent != null && percent > 0) {
            return MoneyUtils.calculateRatePriceFloor(basePrice, Double.valueOf(percent));
        }
        return 0;
    }

}