package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.util.number.MoneyUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordPageReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateProductPriceRespVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateProductsRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordStatusEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateAddReqBO;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.UserAffiliateSummaryRespBO;
import cn.iocoder.yudao.module.swap.service.config.SwapConfigService;
import lombok.extern.slf4j.Slf4j;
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
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * 佣金记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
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
                .setTotalPrice(user.getBrokeragePrice() + brokeragePrice)
                .setTitle(title)
                .setDescription(StrUtil.format(bizType.getDescription(), MoneyUtils.fenToYuanStr(Math.abs(brokeragePrice))))
                .setFrozenDays(0);
        affiliateRecordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBrokerage(Long userId, Long siteId, AffiliateRecordBizTypeEnum bizType, AffiliateAddReqBO bo) {
        SwapConfigDO memberConfig = swapConfigService.getTradeConfig(siteId);
        // 0 未启用分销功能
        if (memberConfig == null || !BooleanUtil.isTrue(memberConfig.getBrokerageEnabled())) {
            log.error("[addBrokerage][增加佣金失败：brokerageEnabled 未配置，userId({}) bizType({}) bo({})", userId, bizType, bo);
            return;
        }

        // 1.1 获得一级推广人
        SwapAffiliateUserDO firstUser = affiliateUserService.getBindAffiliateUser(userId);
        if (firstUser == null || !BooleanUtil.isTrue(firstUser.getBrokerageEnabled())) {
            return;
        }
        // 1.2 计算一级分佣
        addBrokerage(firstUser, siteId, bo, memberConfig.getBrokerageFrozenDays(), memberConfig.getBrokerageFirstPercent(),
                bizType, 1);

        // 2.1 获得二级推广员
        if (firstUser.getBindUserId() == null) {
            return;
        }
        SwapAffiliateUserDO secondUser = affiliateUserService.getAffiliateUser(firstUser.getBindUserId());
        if (secondUser == null || !BooleanUtil.isTrue(secondUser.getBrokerageEnabled())) {
            return;
        }
        // 2.2 计算二级分佣
        addBrokerage(secondUser, siteId, bo, memberConfig.getBrokerageFrozenDays(), memberConfig.getBrokerageSecondPercent(),
                bizType, 2);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelBrokerage(AffiliateRecordBizTypeEnum bizType, String bizId) {
        List<SwapAffiliateRecordDO> records = affiliateRecordMapper.selectListByBizTypeAndBizId(bizType.getType(), bizId);
        if (CollUtil.isEmpty(records)) {
            log.error("[cancelBrokerage][bizId({}) bizType({}) 更新为已失效失败：记录不存在]", bizId, bizType);
            return;
        }

        records.forEach(record -> {
            // 1. 更新佣金记录为已失效
            SwapAffiliateRecordDO updateObj = new SwapAffiliateRecordDO().setStatus(AffiliateRecordStatusEnum.CANCEL.getStatus());
            int updateRows = affiliateRecordMapper.updateByIdAndStatus(record.getId(), record.getStatus(), updateObj);
            if (updateRows == 0) {
                log.error("[cancelBrokerage][record({}) 更新为已失效失败]", record.getId());
                return;
            }
            // 2. 更新用户的佣金
            if (AffiliateRecordStatusEnum.WAIT_SETTLEMENT.getStatus().equals(record.getStatus())) {
                affiliateUserService.updateUserFrozenPrice(record.getUserId(), -record.getPrice());
            } else if (AffiliateRecordStatusEnum.SETTLEMENT.getStatus().equals(record.getStatus())) {
                affiliateUserService.updateUserPrice(record.getUserId(), -record.getPrice());
            }
        });
    }

    /**
     * 增加用户佣金
     *
     * @param user                用户
     * @param bo                  佣金增加参数列表
     * @param brokerageFrozenDays 冻结天数
     * @param brokeragePercent    佣金比例
     * @param bizType             业务类型
     * @param sourceUserLevel     来源用户等级
     */
    private void addBrokerage(SwapAffiliateUserDO user, Long siteId, AffiliateAddReqBO bo, Integer brokerageFrozenDays,
                              Integer brokeragePercent, AffiliateRecordBizTypeEnum bizType, Integer sourceUserLevel) {
        // 1.1 处理冻结时间
        LocalDateTime unfreezeTime = null;
        Integer status;
        boolean hasFrozenDays = brokerageFrozenDays != null && brokerageFrozenDays > 0;
        if (hasFrozenDays) {
            unfreezeTime = LocalDateTime.now().plusDays(brokerageFrozenDays);
            status = AffiliateRecordStatusEnum.WAIT_SETTLEMENT.getStatus();
        }else{
            brokerageFrozenDays = 0;
            status = AffiliateRecordStatusEnum.SETTLEMENT.getStatus();
        }

        // 计算分佣
        Integer fixedPrice;
        if (Objects.equals(sourceUserLevel, 1)) {
            fixedPrice = bo.getFirstFixedPrice();
        } else if (Objects.equals(sourceUserLevel, 2)) {
            fixedPrice = bo.getSecondFixedPrice();
        } else {
            throw new IllegalArgumentException(StrUtil.format("用户等级({}) 不合法", sourceUserLevel));
        }
        int brokeragePrice = calculatePrice(bo.getBasePrice(), brokeragePercent, fixedPrice);
        if (brokeragePrice <= 0) {
            return;
        }


        // 创建记录实体
        SwapAffiliateRecordDO record = new SwapAffiliateRecordDO()
                .setUserId(user.getId())
                .setSiteId(siteId)
                .setBizId(bo.getBizId())
                .setBizType(bizType.getType())
                .setStatus(AffiliateRecordStatusEnum.SETTLEMENT.getStatus())
                .setPrice(brokeragePrice)
                .setTotalPrice(user.getBrokeragePrice() + brokeragePrice)
                .setTitle(bo.getTitle())
                .setDescription(StrUtil.format(bizType.getDescription(), MoneyUtils.fenToYuanStr(Math.abs(brokeragePrice))))
                .setStatus(status).setFrozenDays(brokerageFrozenDays).setUnfreezeTime(unfreezeTime)
                .setSourceUserLevel(sourceUserLevel)
                .setSourceUserId(bo.getSourceUserId());

        // 1.3 保存佣金记录
        affiliateRecordMapper.insert(record);

        // 2. 更新用户佣金
        if (hasFrozenDays) { // 更新用户冻结佣金
            affiliateUserService.updateUserFrozenPrice(user.getId(), brokeragePrice);
        } else { // 更新用户可用佣金
            affiliateUserService.updateUserPrice(user.getId(), brokeragePrice);
        }
    }

    @Override
    public AppAffiliateProductPriceRespVO calculateProductBrokeragePrice(Long userId, Long siteId, Long spuId) {
        // 1. 构建默认的返回值
        AppAffiliateProductPriceRespVO respVO = new AppAffiliateProductPriceRespVO()
                .setEnabled(false)
                .setBrokeragePrice(0);
        // 2.1 校验分销功能是否开启
        SwapConfigDO swapConfig = swapConfigService.getTradeConfig(siteId);
        if (swapConfig == null || BooleanUtil.isFalse(swapConfig.getBrokerageEnabled())) {
            return respVO;
        }
        // 2.2 校验用户是否有分销资格
        Boolean userHasAffiliateRight = affiliateUserService.getUserAffiliateEnabled(userId, siteId);
        if (BooleanUtil.isFalse(userHasAffiliateRight)) {
            return respVO;
        }
        // 2.3 校验商品是否存在
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(spuId);
        if (tool == null) {
            return respVO;
        }
        Integer firstLevelBrokeragePercent = swapConfig.getBrokerageFirstPercent();
        return buildAffiliatePriceResp(tool, userHasAffiliateRight, firstLevelBrokeragePercent);
    }

    @Override
    public List<AppAffiliateProductsRespVO> calculateProductAffiliatePrice(Long userId,
                                                                           Long siteId,
                                                                           List<CmsToolsDTO> toolList) {
        // 2.1 校验分销功能是否开启
        SwapConfigDO swapConfig = swapConfigService.getTradeConfig(siteId);
        if (swapConfig == null || BooleanUtil.isFalse(swapConfig.getBrokerageEnabled())) {
            return Collections.emptyList();
        }
        // 2.2 校验用户是否有分销资格
        Boolean userHasAffiliateRight = affiliateUserService.getUserAffiliateEnabled(userId, siteId);
        if (BooleanUtil.isFalse(userHasAffiliateRight)) {
            return Collections.emptyList();
        }
        Integer firstLevelBrokeragePercent = swapConfig.getBrokerageFirstPercent();

        List<AppAffiliateProductsRespVO> respList = new ArrayList<>();
        toolList.forEach(tool -> {
            AppAffiliateProductsRespVO vo = BeanUtils.toBean(tool, AppAffiliateProductsRespVO.class);
            AppAffiliateProductPriceRespVO affiliatePrice = buildAffiliatePriceResp(tool, userHasAffiliateRight, firstLevelBrokeragePercent);
            vo.setEnabled(affiliatePrice.getEnabled());
            vo.setBrokeragePrice(affiliatePrice.getBrokeragePrice());
            vo.setPrice(tool.getPrice() * tool.getDiscount() / 100);
            vo.setOriginalPrice(tool.getPrice());
            respList.add(vo);
        });

        return respList;
    }

    /**
     * 构建单个工具的分销价格响应对象
     */
    private AppAffiliateProductPriceRespVO buildAffiliatePriceResp(CmsToolsDTO tool,
                                                                   Boolean userEnabled,
                                                                   Integer brokeragePercent) {
        // 初始化响应对象
        AppAffiliateProductPriceRespVO respVO = new AppAffiliateProductPriceRespVO();
        respVO.setEnabled(userEnabled);

        // 计算分销价格
        int brokeragePrice;
        int fixedAffiliatePrice = 0;
        int originalToolPrice = 0;
        //if (Boolean.TRUE.equals(tool.getAffiliateType())) {
        //    // 固定分销价模式
        //    fixedAffiliatePrice = ObjectUtil.defaultIfNull(tool.getFirstAffiliatePrice(), 0);
        //} else {
        //
        //}
        // 按比例计算模式
        originalToolPrice = ObjectUtil.defaultIfNull(tool.getPrice(), 0);
        brokeragePrice = calculatePrice(originalToolPrice, brokeragePercent, fixedAffiliatePrice);

        respVO.setBrokeragePrice(brokeragePrice);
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

    @Override
    public int unfreezeRecord() {
        // 1. 查询冻结的佣金记录
        List<SwapAffiliateRecordDO> records = affiliateRecordMapper.selectList(
                new LambdaQueryWrapperX<SwapAffiliateRecordDO>()
                        .eq(SwapAffiliateRecordDO::getStatus, AffiliateRecordStatusEnum.WAIT_SETTLEMENT.getStatus())
                        .lt(SwapAffiliateRecordDO::getUnfreezeTime, LocalDateTime.now()));
        if (CollUtil.isEmpty(records)) {
            return 0;
        }

        // 2. 遍历执行
        int count = 0;
        for (SwapAffiliateRecordDO record : records) {
            try {
                boolean success = getSelf().unfreezeRecord(record);
                if (success) {
                    count++;
                }
            } catch (Exception e) {
                log.error("[unfreezeRecord][record({}) 更新为已结算失败]", record.getId(), e);
            }
        }
        return count;
    }

    /**
     * 解冻单条佣金记录
     *
     * @param record 佣金记录
     * @return 解冻是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean unfreezeRecord(SwapAffiliateRecordDO record) {
        // 更新记录状态
        SwapAffiliateRecordDO updateObj = new SwapAffiliateRecordDO()
                .setStatus(AffiliateRecordStatusEnum.SETTLEMENT.getStatus())
                .setUnfreezeTime(LocalDateTime.now());
        int updateRows = affiliateRecordMapper.updateByIdAndStatus(record.getId(), record.getStatus(), updateObj);
        if (updateRows == 0) {
            log.error("[unfreezeRecord][record({}) 更新为已结算失败]", record.getId());
            return false;
        }

        // 更新用户冻结佣金
        affiliateUserService.updateFrozenPriceDecrAndPriceIncr(record.getUserId(), -record.getPrice());
        log.info("[unfreezeRecord][record({}) 更新为已结算成功]", record.getId());
        return true;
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

    /**
     * 获得自身的代理对象，解决 AOP 生效问题
     *
     * @return 自己
     */
    private SwapAffiliateRecordServiceImpl getSelf() {
        return SpringUtil.getBean(getClass());
    }
}