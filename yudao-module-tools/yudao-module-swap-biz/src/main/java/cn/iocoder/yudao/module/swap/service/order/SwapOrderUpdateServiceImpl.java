package cn.iocoder.yudao.module.swap.service.order;

import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.member.api.point.MemberPointApi;
import cn.iocoder.yudao.module.member.api.tool.MemberToolAccessApi;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.pay.api.order.PayOrderApi;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderCreateReqDTO;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderRespDTO;
import cn.iocoder.yudao.module.pay.enums.order.PayOrderStatusEnum;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.dal.mysql.order.SwapOrderMapper;
import cn.iocoder.yudao.module.swap.dal.redis.no.SwapNoRedisDAO;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderOperateTypeEnum;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderRefundStatusEnum;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderStatusEnum;
import cn.iocoder.yudao.module.swap.framework.order.config.SwapOrderProperties;
import cn.iocoder.yudao.module.swap.framework.order.core.annotations.SwapOrderLog;
import cn.iocoder.yudao.module.swap.framework.order.core.utils.SwapOrderLogUtils;
import cn.iocoder.yudao.module.swap.service.price.SwapPriceService;
import cn.iocoder.yudao.module.swap.service.price.bo.SwapPriceCalculateRespBO;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.addTime;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getTerminal;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 16:56
 **/
@Service
@Validated
@Slf4j
public class SwapOrderUpdateServiceImpl implements SwapOrderUpdateService{

    @Resource
    private SwapOrderMapper swapOrderMapper;

    @Resource
    private SwapNoRedisDAO swapNoRedisDAO;

    @Resource
    private SwapPriceService swapPriceService;

    @Resource
    private MemberPointApi memberPointApi;

    @Resource
    private PayOrderApi payOrderApi;

    @Resource
    private SwapOrderProperties swapOrderProperties;

    @Resource
    private MemberToolAccessApi memberToolAccessApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapOrderLog(operateType = SwapOrderOperateTypeEnum.MEMBER_CREATE)
    public SwapOrderDO createOrder(AppSwapOrderCreateReqVO createReqVO) {

        // 1.1 价格计算
        SwapPriceCalculateRespBO calculateRespBO = calculatePrice(createReqVO);
        SwapOrderDO order = new SwapOrderDO();
        order.setId(IdUtils.getSnowflakeId());
        order.setUserId(createReqVO.getUserId());
        order.setUserRemark(createReqVO.getRemark());
        order.setReceiverMobile(createReqVO.getReceiverMobile());
        order.setTotalPrice(calculateRespBO.getTotalPrice());
        order.setDiscountPrice(calculateRespBO.getDiscountPrice());
        order.setPointPrice(calculateRespBO.getPointPrice());
        order.setVipPrice(calculateRespBO.getVipPrice());
        order.setPayPrice(calculateRespBO.getPayPrice());
        order.setItemId(calculateRespBO.getItemId());
        order.setQuantity(calculateRespBO.getQuantity());
        order.setType(0);
        order.setUsePoint(calculateRespBO.getUsePoint());
        order.setGivePoint(calculateRespBO.getGivePoint());
        order.setNo(swapNoRedisDAO.generate(SwapNoRedisDAO.SWAP_ORDER_NO_PREFIX));
        order.setStatus(SwapOrderStatusEnum.UNPAID.getStatus());
        order.setUserIp(getClientIP()).setTerminal(getTerminal());
        // 支付 + 退款信息
        order.setAdjustPrice(0).setPayStatus(false);
        order.setRefundStatus(SwapOrderRefundStatusEnum.NONE.getStatus()).setRefundPrice(0);
        // 商品信息
        order.setSubject(calculateRespBO.getSubject());
        order.setDescription(calculateRespBO.getDescription());

        // 2. 订单创建前的逻辑 (暂无）

        // 3. 保存订单
        swapOrderMapper.insert( order);
        // 4. 订单创建后的逻辑
        afterCreateTradeOrder(order);
        return order;
    }



    private void afterCreateTradeOrder(SwapOrderDO order) {
        // 1. 执行订单创建后置处理器
        reducePoint(order.getUserId(), order.getUsePoint(), MemberPointBizTypeEnum.ORDER_USE, order.getId());
        // 3. 生成预支付
        // 特殊情况：积分兑换时，可能支付金额为零
        if (order.getPayPrice() > 0) {
            createPayOrder(order);
        }
        // 4. 插入订单日志
        SwapOrderLogUtils.setOrderInfo(order.getId(), null, order.getStatus());
    }

    private void createPayOrder(SwapOrderDO order) {
        // 创建支付单，用于后续的支付
        PayOrderCreateReqDTO payOrderCreateReqDTO = new PayOrderCreateReqDTO()
                .setAppKey(swapOrderProperties.getPayAppKey())
                .setUserIp(order.getUserIp())
                .setMerchantOrderId(String.valueOf(order.getId()))
                .setPrice(order.getPayPrice())
                .setExpireTime(addTime(swapOrderProperties.getPayExpireTime()))
                .setSubject(StrUtils.maxLength(order.getSubject(), PayOrderCreateReqDTO.SUBJECT_MAX_LENGTH))
                .setBody(StrUtils.maxLength(order.getDescription(), PayOrderCreateReqDTO.SUBJECT_MAX_LENGTH));

        Long payOrderId = payOrderApi.createOrder(payOrderCreateReqDTO);
        // 更新到交易单上
        swapOrderMapper.updateById(new SwapOrderDO().setId(order.getId()).setPayOrderId(payOrderId));
        order.setPayOrderId(payOrderId);
    }

    private SwapPriceCalculateRespBO calculatePrice(AppSwapOrderCreateReqVO createReqVO) {
        return swapPriceService.calculateOrderPrice(createReqVO);
    }


    void reducePoint(Long userId, Integer point, MemberPointBizTypeEnum bizType, Long bizId){
        if (point != null && point > 0) {
            memberPointApi.reducePoint(userId, point, bizType.getType(), String.valueOf(bizId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapOrderLog(operateType = SwapOrderOperateTypeEnum.MEMBER_PAY)
    public void updateOrderPaid(Long id, Long payOrderId) {
        // 1.1 校验订单是否存在
        SwapOrderDO order = validateOrderExists(id);
        // 1.2 校验订单已支付
        if (!SwapOrderStatusEnum.isUnpaid(order.getStatus()) || order.getPayStatus()) {
            // 特殊：如果订单已支付，且支付单号相同，直接返回，说明重复回调
            if (ObjectUtil.equals(order.getPayOrderId(), payOrderId)) {
                log.warn("[updateOrderPaid][order({}) 已支付，且支付单号相同({})，直接返回]", order, payOrderId);
                return;
            }
            log.error("[updateOrderPaid][order({}) 支付单不匹配({})，请进行处理！order 数据是：{}]",
                    id, payOrderId, JsonUtils.toJsonString(order));
            throw exception(ORDER_UPDATE_PAID_FAIL_PAY_ORDER_ID_ERROR);
        }

        // 2. 校验支付订单的合法性
        PayOrderRespDTO payOrder = validatePayOrderPaid(order, payOrderId);

        // 3. 更新 TradeOrderDO 状态为已支付
        int updateCount = swapOrderMapper.updateByIdAndStatus(id, order.getStatus(),
                new SwapOrderDO().setStatus(SwapOrderStatusEnum.COMPLETED.getStatus()).setPayStatus(true)
                        .setPayTime(LocalDateTime.now()).setPayChannelCode(payOrder.getChannelCode()));
        if (updateCount == 0) {
            throw exception(ORDER_UPDATE_PAID_STATUS_NOT_UNPAID);
        }

        // 更新用户权限表
        memberToolAccessApi.updateToolAccess(order.getItemId(), order.getUserId(),
                ServletUtils.getCurrentSite(),
                order.getQuantity());
        // 5. 记录订单日志
        SwapOrderLogUtils.setOrderInfo(order.getId(), order.getStatus(), SwapOrderStatusEnum.COMPLETED.getStatus());
        SwapOrderLogUtils.setUserInfo(order.getUserId(), UserTypeEnum.MEMBER.getValue());
    }

    private PayOrderRespDTO validatePayOrderPaid(SwapOrderDO order, Long payOrderId) {
        // 1. 校验支付单是否存在
        PayOrderRespDTO payOrder = payOrderApi.getOrder(payOrderId);
        if (payOrder == null) {
            log.error("[validatePayOrderPaid][order({}) payOrder({}) 不存在，请进行处理！]", order.getId(), payOrderId);
            throw exception(ORDER_NOT_FOUND);
        }

        // 2.1 校验支付单已支付
        if (!PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
            log.error("[validatePayOrderPaid][order({}) payOrder({}) 未支付，请进行处理！payOrder 数据是：{}]",
                    order.getId(), payOrderId, JsonUtils.toJsonString(payOrder));
            throw exception(ORDER_UPDATE_PAID_FAIL_PAY_ORDER_STATUS_NOT_SUCCESS);
        }
        // 2.2 校验支付金额一致
        if (ObjectUtil.notEqual(payOrder.getPrice(), order.getPayPrice())) {
            log.error("[validatePayOrderPaid][order({}) payOrder({}) 支付金额不匹配，请进行处理！order 数据是：{}，payOrder 数据是：{}]",
                    order.getId(), payOrderId, JsonUtils.toJsonString(order), JsonUtils.toJsonString(payOrder));
            throw exception(ORDER_UPDATE_PAID_FAIL_PAY_PRICE_NOT_MATCH);
        }
        // 2.2 校验支付订单匹配（二次）
        if (ObjectUtil.notEqual(payOrder.getMerchantOrderId(), order.getId().toString())) {
            log.error("[validatePayOrderPaid][order({}) 支付单不匹配({})，请进行处理！payOrder 数据是：{}]",
                    order.getId(), payOrderId, JsonUtils.toJsonString(payOrder));
            throw exception(ORDER_UPDATE_PAID_FAIL_PAY_ORDER_ID_ERROR);
        }
        return payOrder;
    }

    @NotNull
    private SwapOrderDO validateOrderExists(Long id) {
        SwapOrderDO order = swapOrderMapper.selectById(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return order;
    }
}
