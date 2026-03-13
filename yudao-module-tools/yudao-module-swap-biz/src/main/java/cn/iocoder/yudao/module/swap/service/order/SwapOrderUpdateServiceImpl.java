package cn.iocoder.yudao.module.swap.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.number.MoneyUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.member.api.point.MemberPointApi;
import cn.iocoder.yudao.module.member.api.tool.MemberToolAccessApi;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderCreateReqDTO;
import cn.iocoder.yudao.module.pay.dal.dataobject.order.PayOrderDO;
import cn.iocoder.yudao.module.pay.enums.order.PayOrderStatusEnum;
import cn.iocoder.yudao.module.pay.service.order.PayOrderService;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.SwapOrderRemarkReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.order.vo.SwapOrderUpdatePriceReqVO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderDetailRespVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.dal.mysql.order.SwapOrderMapper;
import cn.iocoder.yudao.module.swap.dal.redis.no.SwapNoRedisDAO;
import cn.iocoder.yudao.module.swap.enums.order.*;
import cn.iocoder.yudao.module.swap.framework.order.config.SwapOrderProperties;
import cn.iocoder.yudao.module.swap.framework.order.core.annotations.SwapOrderLog;
import cn.iocoder.yudao.module.swap.framework.order.core.utils.SwapOrderLogUtils;
import cn.iocoder.yudao.module.swap.service.order.handler.SwapOrderHandler;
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
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.addTime;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.minusTime;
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
    private PayOrderService payOrderService;

    @Resource
    private SwapOrderProperties swapOrderProperties;

    @Resource
    private MemberToolAccessApi memberToolAccessApi;

    @Resource
    private List<SwapOrderHandler> swapOrderHandlers;


    @Override
    public AppSwapOrderDetailRespVO getOrderInfo(AppSwapOrderCreateReqVO createReqVO) {
        // 1.1 价格计算
        SwapPriceCalculateRespBO calculateRespBO = calculatePrice(createReqVO);
        AppSwapOrderDetailRespVO order = BeanUtils.toBean(calculateRespBO, AppSwapOrderDetailRespVO.class);
        order.setNo(swapNoRedisDAO.generate(SwapNoRedisDAO.SWAP_ORDER_NO_PREFIX));
        order.setCreateTime(LocalDateTime.now());
        return order;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapOrderLog(operateType = SwapOrderOperateTypeEnum.MEMBER_CREATE)
    public SwapOrderDO createOrder(AppSwapOrderCreateReqVO createReqVO) {

        // 1.1 价格计算
        SwapPriceCalculateRespBO calculateRespBO = calculatePrice(createReqVO);
        SwapOrderDO order = BeanUtils.toBean(calculateRespBO, SwapOrderDO.class);
        order.setId(IdUtils.getSnowflakeId());
        order.setUserId(createReqVO.getUserId());
        order.setUserType(createReqVO.getUserType() == null ? UserTypeEnum.MEMBER.getValue() : createReqVO.getUserType());
        order.setSiteId(createReqVO.getSiteId() != null ? createReqVO.getSiteId() : 0);
        order.setUserRemark(createReqVO.getRemark());
        order.setNo(swapNoRedisDAO.generate(SwapNoRedisDAO.SWAP_ORDER_NO_PREFIX));
        order.setStatus(SwapOrderStatusEnum.UNPAID.getStatus());
        order.setUserIp(getClientIP()).setTerminal(getTerminal());
        // 支付 + 退款信息
        order.setAdjustPrice(0).setPayStatus(false);
        order.setRefundStatus(SwapOrderRefundStatusEnum.NONE.getStatus()).setRefundPrice(0);
        // 商品信息
        order.setAfterSaleStatus(SwapOrderAfterSaleStatusEnum.NONE.getStatus());
        // 2. 订单创建前的逻辑
        swapOrderHandlers.forEach(handler -> handler.beforeOrderCreate(order));
        // 3. 保存订单
        swapOrderMapper.insert(order);
        // 4. 订单创建后的逻辑
        afterCreateTradeOrder(order);
        return order;
    }

    private void afterCreateTradeOrder(SwapOrderDO order) {
        // 1. 执行订单创建后置处理器
        //swapOrderHandlers.forEach(handler -> handler.afterOrderCreate(order));
        //reducePoint(order.getUserId(), order.getUsePoint(), MemberPointBizTypeEnum.ORDER_USE, order.getId());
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
                .setSubject(StrUtils.maxLength(order.getItemName(), PayOrderCreateReqDTO.SUBJECT_MAX_LENGTH))
                .setBody(StrUtils.maxLength(order.getItemDescription(), PayOrderCreateReqDTO.SUBJECT_MAX_LENGTH));

        Long payOrderId = payOrderService.createOrder(payOrderCreateReqDTO);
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
        PayOrderDO payOrder = validatePayOrderPaid(order, payOrderId);

        // 3. 更新 TradeOrderDO 状态为已支付
        int updateCount = swapOrderMapper.updateByIdAndStatus(id, order.getStatus(),
                new SwapOrderDO().setStatus(SwapOrderStatusEnum.COMPLETED.getStatus()).setPayStatus(true)
                        .setPayTime(LocalDateTime.now()).setPayChannelCode(payOrder.getChannelCode()));
        if (updateCount == 0) {
            throw exception(ORDER_UPDATE_PAID_STATUS_NOT_UNPAID);
        }

        if(SwapOrderTypeEnum.TOOLS.getType().equals(order.getType())){
            swapOrderHandlers.forEach(handler -> handler.afterPayOrder(order));
            // 更新用户权限表
            memberToolAccessApi.updateToolAccess(order.getItemId(), order.getUserId(),
                    order.getSiteId(),
                    order.getQuantity());
        }

        // 题库订单 - 支付成功后更新用户题库权限
        if (SwapOrderTypeEnum.isQuestionBank(order.getType())) {
            // itemId就是题库套餐ID，quantity表示购买数量（或有效期天数）
            memberToolAccessApi.updateToolAccess(order.getItemId(), order.getUserId(),
                    order.getSiteId(),
                    order.getQuantity() != null && order.getQuantity() > 0 ? order.getQuantity() : 1);
        }
        // 5. 记录订单日志
        SwapOrderLogUtils.setOrderInfo(order.getId(), order.getStatus(), SwapOrderStatusEnum.COMPLETED.getStatus());
        SwapOrderLogUtils.setUserInfo(order.getUserId(), UserTypeEnum.MEMBER.getValue());
    }

    @Override
    public void syncOrderPayStatusQuietly(Long id, Long payOrderId) {
        PayOrderDO payOrder = payOrderService.getOrder(payOrderId);
        if (payOrder == null) {
            return;
        }
        if (!PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
            return;
        }
        try {
            getSelf().updateOrderPaid(id, payOrderId);
        } catch (Throwable e) {
            log.warn("[syncOrderPayStatusQuietly][id({}) payOrderId({}) 同步支付状态失败]", id, payOrderId, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapOrderLog(operateType = SwapOrderOperateTypeEnum.MEMBER_CANCEL)
    public void cancelOrderByMember(Long userId, Long id) {
        // 1.1 校验存在
        SwapOrderDO order = swapOrderMapper.selectOrderByIdAndUserId(id, userId);
        if (order == null) {
            throw exception(ORDER_NOT_FOUND);
        }
        // 1.2 校验状态
        if (ObjectUtil.notEqual(order.getStatus(), SwapOrderStatusEnum.UNPAID.getStatus())) {
            throw exception(ORDER_CANCEL_FAIL_STATUS_NOT_UNPAID);
        }

        // 2. 取消订单
        cancelOrder0(order, SwapOrderCancelTypeEnum.MEMBER_CANCEL);
    }

    @Override
    public int cancelOrderBySystem() {
        // 1. 查询过期的待支付订单
        LocalDateTime expireTime = minusTime(swapOrderProperties.getPayExpireTime());
        List<SwapOrderDO> orders = swapOrderMapper.selectListByStatusAndCreateTimeLt(
                SwapOrderStatusEnum.UNPAID.getStatus(), expireTime);
        if (CollUtil.isEmpty(orders)) {
            return 0;
        }

        // 2. 遍历执行，逐个取消
        int count = 0;
        for (SwapOrderDO order : orders) {
            try {
                getSelf().cancelOrderBySystem(order);
                count++;
            } catch (Throwable e) {
                log.error("[cancelOrderBySystem][order({}) 过期订单异常]", order.getId(), e);
            }
        }
        return count;
    }


    /**
     * 自动取消单个订单
     *
     * @param order 订单
     */
    @Transactional(rollbackFor = Exception.class)
    @SwapOrderLog(operateType = SwapOrderOperateTypeEnum.SYSTEM_CANCEL)
    public void cancelOrderBySystem(SwapOrderDO order) {
        cancelOrder0(order, SwapOrderCancelTypeEnum.PAY_TIMEOUT);
    }

    /**
     * 取消订单的核心实现
     *
     * @param order      订单
     * @param cancelType 取消类型
     */
    private void cancelOrder0(SwapOrderDO order, SwapOrderCancelTypeEnum cancelType) {
        // 1. 更新 TradeOrderDO 状态为已取消
        int updateCount = swapOrderMapper.updateByIdAndStatus(order.getId(), order.getStatus(),
                new SwapOrderDO().setStatus(SwapOrderStatusEnum.CANCELED.getStatus())
                        .setCancelType(cancelType.getType()).setCancelTime(LocalDateTime.now()));
        if (updateCount == 0) {
            throw exception(ORDER_CANCEL_FAIL_STATUS_NOT_UNPAID);
        }
        swapOrderHandlers.forEach(handler -> handler.afterCancelOrder(order));

        // 2. 增加订单日志
        SwapOrderLogUtils.setOrderInfo(order.getId(), order.getStatus(), SwapOrderStatusEnum.CANCELED.getStatus());
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapOrderLog(operateType = SwapOrderOperateTypeEnum.MEMBER_DELETE)
    public void deleteOrder(Long userId, Long id) {
        // 1.1 校验存在
        SwapOrderDO order = swapOrderMapper.selectOrderByIdAndUserId(id, userId);
        if (order == null) {
            throw exception(ORDER_NOT_FOUND);
        }
        // 1.2 校验状态
        if (ObjectUtil.notEqual(order.getStatus(), SwapOrderStatusEnum.CANCELED.getStatus())) {
            throw exception(ORDER_DELETE_FAIL_STATUS_NOT_CANCEL);
        }
        // 2. 删除订单
        swapOrderMapper.deleteById(id);

        // 3. 记录日志
        SwapOrderLogUtils.setOrderInfo(order.getId(), order.getStatus(), order.getStatus());
    }

    @Override
    public void updateOrderWhenAfterSaleCreate(Long id, Long afterSaleId) {
        // 更新订单项
        updateOrderAfterSaleStatus(id, SwapOrderAfterSaleStatusEnum.NONE.getStatus(),
                SwapOrderAfterSaleStatusEnum.APPLY.getStatus(), afterSaleId);
    }

    @Override
    public void updateOrderWhenAfterSaleCancel(Long id) {
        // 更新订单项
        updateOrderAfterSaleStatus(id, SwapOrderAfterSaleStatusEnum.APPLY.getStatus(),
                SwapOrderAfterSaleStatusEnum.NONE.getStatus(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderWhenAfterSaleSuccess(Long id, Integer refundPrice) {
        updateOrderAfterSaleStatus(id, SwapOrderAfterSaleStatusEnum.APPLY.getStatus(),
                SwapOrderAfterSaleStatusEnum.SUCCESS.getStatus(), null);

        SwapOrderDO order = swapOrderMapper.selectById(id);
        Integer orderRefundPrice = order.getRefundPrice() + refundPrice;
        Integer orderRefundPoint = order.getRefundPoint() + order.getUsePoint();
        Integer refundStatus = isAllOrderItemAfterSaleSuccess(order) ?
                SwapOrderRefundStatusEnum.ALL.getStatus() // 如果都售后成功，则需要取消订单
                : SwapOrderRefundStatusEnum.PART.getStatus();

        swapOrderMapper.updateById(
                new SwapOrderDO().setId(order.getId())
                        .setRefundStatus(refundStatus)
                        .setRefundPrice(orderRefundPrice)
                        .setRefundPoint(orderRefundPoint));
        // 2.2 如果全部退款，则进行取消订单
        getSelf().cancelOrderByAfterSale(order, orderRefundPrice);
    }


    /**
     * 如果金额全部被退款，则取消订单
     * 如果还有未被退款的金额，则无需取消订单
     *
     * @param order       订单
     * @param refundPrice 退款金额
     */
    @SwapOrderLog(operateType = SwapOrderOperateTypeEnum.ADMIN_CANCEL_AFTER_SALE)
    public void cancelOrderByAfterSale(SwapOrderDO order, Integer refundPrice) {
        // 1. 更新订单
        if (refundPrice < order.getPayPrice()) {
            return;
        }
        swapOrderMapper.updateById(
                new SwapOrderDO()
                        .setId(order.getId())
                        .setStatus(SwapOrderStatusEnum.CANCELED.getStatus())
                        .setCancelType(SwapOrderCancelTypeEnum.AFTER_SALE_CLOSE.getType())
                        .setCancelTime(LocalDateTime.now()));

        // 2. 执行 TradeOrderHandler 的后置处理
        swapOrderHandlers.forEach(handler -> handler.afterCancelOrder(order));
    }


    /**
     * 判断指定订单的所有订单项，是不是都售后成功
     *
     * @return 是否都售后成功
     */
    private boolean isAllOrderItemAfterSaleSuccess(SwapOrderDO order) {
       return Objects.equals(order.getPayPrice(), order.getRefundPrice());
    }


    @Override
    public void updateOrderRemark(SwapOrderRemarkReqVO reqVO) {
        validateOrderExists(reqVO.getId());
        SwapOrderDO orderDO = new SwapOrderDO()
                .setId(reqVO.getId())
                .setRemark(reqVO.getRemark());
        swapOrderMapper.updateById(orderDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapOrderLog(operateType = SwapOrderOperateTypeEnum.ADMIN_UPDATE_PRICE)
    public void updateOrderPrice(SwapOrderUpdatePriceReqVO reqVO) {
        // 1.1 校验交易订单
        SwapOrderDO order = validateOrderExists(reqVO.getId());
        if (order.getPayStatus()) {
            throw exception(ORDER_UPDATE_PRICE_FAIL_PAID);
        }
        // 1.2 校验调价金额是否变化
        if (order.getAdjustPrice() > 0) {
            throw exception(ORDER_UPDATE_PRICE_FAIL_ALREADY);
        }
        // 1.3 支付价格不能为 0
        int newPayPrice = order.getPayPrice() + reqVO.getAdjustPrice();
        if (newPayPrice <= 0) {
            throw exception(ORDER_UPDATE_PRICE_FAIL_PRICE_ERROR);
        }

        // 2. 更新订单
        swapOrderMapper.updateById(new SwapOrderDO()
                .setId(order.getId())
                .setAdjustPrice(reqVO.getAdjustPrice() + order.getAdjustPrice())
                .setPayPrice(newPayPrice));

        // 4. 更新支付订单
        payOrderService.updatePayOrderPrice(order.getPayOrderId(), newPayPrice);

        // 5. 记录订单日志
        SwapOrderLogUtils.setOrderInfo(order.getId(), order.getStatus(), order.getStatus(),
                MapUtil.<String, Object>builder().put("oldPayPrice", MoneyUtils.fenToYuanStr(order.getPayPrice()))
                        .put("adjustPrice", MoneyUtils.fenToYuanStr(reqVO.getAdjustPrice()))
                        .put("newPayPrice", MoneyUtils.fenToYuanStr(newPayPrice)).build());
    }



    private void updateOrderAfterSaleStatus(Long id, Integer oldAfterSaleStatus, Integer newAfterSaleStatus, Long afterSaleId) {
        // 更新订单项
        int updateCount = swapOrderMapper.updateAfterSaleStatus(id, oldAfterSaleStatus, newAfterSaleStatus, afterSaleId);
        if (updateCount <= 0) {
            throw exception(ORDER_UPDATE_AFTER_SALE_STATUS_FAIL);
        }

    }


    private PayOrderDO validatePayOrderPaid(SwapOrderDO order, Long payOrderId) {
        // 1. 校验支付单是否存在
        PayOrderDO payOrder = payOrderService.getOrder(payOrderId);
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

    /**
     * 获得自身的代理对象，解决 AOP 生效问题
     *
     * @return 自己
     */
    private SwapOrderUpdateServiceImpl getSelf() {
        return SpringUtil.getBean(getClass());
    }
}
