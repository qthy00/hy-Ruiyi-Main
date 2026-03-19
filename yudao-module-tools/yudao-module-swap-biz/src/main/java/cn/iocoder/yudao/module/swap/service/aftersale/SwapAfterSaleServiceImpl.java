package cn.iocoder.yudao.module.swap.service.aftersale;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.pay.api.refund.PayRefundApi;
import cn.iocoder.yudao.module.pay.api.refund.dto.PayRefundCreateReqDTO;
import cn.iocoder.yudao.module.swap.controller.app.aftersale.vo.AppSwapAfterSaleCreateReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.dal.redis.no.SwapNoRedisDAO;
import cn.iocoder.yudao.module.swap.enums.aftersale.SwapAfterSaleOperateTypeEnum;
import cn.iocoder.yudao.module.swap.enums.aftersale.SwapAfterSaleStatusEnum;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderAfterSaleStatusEnum;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderStatusEnum;
import cn.iocoder.yudao.module.swap.framework.aftersale.core.annotations.SwapAfterSaleLog;
import cn.iocoder.yudao.module.swap.framework.aftersale.core.utils.SwapAfterSaleLogUtils;
import cn.iocoder.yudao.module.swap.framework.order.config.SwapOrderProperties;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderService;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderUpdateService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.aftersale.SwapAfterSaleMapper;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.swap.enums.ErrorCodeConstants.*;

/**
 * 售后订单 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SwapAfterSaleServiceImpl implements SwapAfterSaleService {

    @Resource
    private SwapAfterSaleMapper swapAfterSaleMapper;

    @Resource
    private SwapOrderUpdateService swapOrderUpdateService;

    @Resource
    private SwapOrderService swapOrderService;

    @Resource
    private SwapNoRedisDAO swapNoRedisDAO;

    @Resource
    private PayRefundApi payRefundApi;

    @Resource
    private SwapOrderProperties swapOrderProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapAfterSaleLog(operateType = SwapAfterSaleOperateTypeEnum.MEMBER_CREATE)
    public Long createAfterSale(Long userId, AppSwapAfterSaleCreateReqVO createReqVO) {
        // 第一步，前置校验
        SwapOrderDO order = validateOrderApplicable(userId, createReqVO);
        // 插入
        SwapAfterSaleDO afterSale = createAfterSale(createReqVO, order);
        // 返回
        return afterSale.getId();
    }


    private SwapAfterSaleDO createAfterSale(AppSwapAfterSaleCreateReqVO createReqVO, SwapOrderDO order) {
        SwapAfterSaleDO afterSale = BeanUtils.toBean(createReqVO, SwapAfterSaleDO.class);
        if(order != null) {
            afterSale.setOrderId(order.getId())
                    .setOrderNo(order.getNo())
                    .setItemId(order.getItemId())
                    .setUserId(order.getUserId())
                    .setItemName(order.getItemName())
                    .setItemLogo(order.getItemLogo())
                    .setItemDescription(order.getItemDescription());
        }
        afterSale.setNo(swapNoRedisDAO.generate(SwapNoRedisDAO.AFTER_SALE_NO_PREFIX));
        afterSale.setStatus(SwapAfterSaleStatusEnum.APPLY.getStatus());
        swapAfterSaleMapper.insert(afterSale);
        // 更新交易订单的售后状态
        if (order != null) {
            swapOrderUpdateService.updateOrderWhenAfterSaleCreate(order.getId(), afterSale.getId());
        }

        // 记录售后日志
        SwapAfterSaleLogUtils.setAfterSaleInfo(afterSale.getId(), null,
                SwapAfterSaleStatusEnum.APPLY.getStatus());

        return afterSale;
    }

    /**
     * 校验交易订单项是否可以申请售后
     *
     * @param userId      用户编号
     * @param createReqVO 售后创建信息
     * @return 交易订单项
     */
    private SwapOrderDO validateOrderApplicable(Long userId, AppSwapAfterSaleCreateReqVO createReqVO) {
        // 校验订单存在
        SwapOrderDO order = swapOrderService.getOrder(userId, createReqVO.getOrderId());
        if (order == null) {
            throw exception(ORDER_NOT_FOUND);
        }
        // 已申请售后，不允许再发起售后申请
        if (!SwapOrderAfterSaleStatusEnum.isNone(order.getAfterSaleStatus())) {
            throw exception(AFTER_SALE_CREATE_FAIL_ORDER_ITEM_APPLIED);
        }
        // 申请的退款金额，不能超过商品的价格
        if (createReqVO.getRefundPrice() > order.getPayPrice()) {
            throw exception(AFTER_SALE_CREATE_FAIL_REFUND_PRICE_ERROR);
        }

        // TODO：超过一定时间，不允许售后
        // 已取消，无法发起售后
        if (SwapOrderStatusEnum.isCanceled(order.getStatus())) {
            throw exception(AFTER_SALE_CREATE_FAIL_ORDER_STATUS_CANCELED);
        }
        // 未支付，无法发起售后
        if (!SwapOrderStatusEnum.havePaid(order.getStatus())) {
            throw exception(AFTER_SALE_CREATE_FAIL_ORDER_STATUS_NO_PAID);
        }
        return order;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapAfterSaleLog(operateType = SwapAfterSaleOperateTypeEnum.MEMBER_CANCEL)
    public void cancelAfterSale(Long userId, Long id) {
        // 校验售后单的状态，并状态待退款
        SwapAfterSaleDO afterSale = swapAfterSaleMapper.selectByIdAndUserId(id, userId);
        if (afterSale == null) {
            throw exception(AFTER_SALE_NOT_EXISTS);
        }
        if (!ObjectUtils.equalsAny(afterSale.getStatus(), SwapAfterSaleStatusEnum.APPLY.getStatus(),
                SwapAfterSaleStatusEnum.SELLER_AGREE.getStatus())) {
            throw exception(AFTER_SALE_CANCEL_FAIL_STATUS_NOT_APPLY_OR_AGREE);
        }

        // 更新售后单的状态为【已取消】
        updateAfterSaleStatus(afterSale.getId(), afterSale.getStatus(), new SwapAfterSaleDO()
                .setStatus(SwapAfterSaleStatusEnum.BUYER_CANCEL.getStatus()));

        // 记录售后日志
        SwapAfterSaleLogUtils.setAfterSaleInfo(afterSale.getId(), afterSale.getStatus(),
                SwapAfterSaleStatusEnum.BUYER_CANCEL.getStatus());

        // TODO 发送售后消息

        // 更新交易订单项的售后状态为【未申请】
        swapOrderUpdateService.updateOrderWhenAfterSaleCancel(afterSale.getOrderId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapAfterSaleLog(operateType = SwapAfterSaleOperateTypeEnum.ADMIN_AGREE_APPLY)
    public void agreeAfterSale(Long userId, Long id) {
        // 校验售后单存在，并状态未审批
        SwapAfterSaleDO afterSale = validateAfterSaleAuditable(id);

        // 更新售后单的状态
        // 标记为 WAIT_REFUND 状态。后续等退款发起成功后，再标记为 COMPLETE 状态
        Integer newStatus = SwapAfterSaleStatusEnum.WAIT_REFUND.getStatus();
        updateAfterSaleStatus(afterSale.getId(), SwapAfterSaleStatusEnum.APPLY.getStatus(),
                new SwapAfterSaleDO().setStatus(newStatus)
                        .setAuditUserId(userId)
                        .setAuditTime(LocalDateTime.now()));

        // 记录售后日志
        SwapAfterSaleLogUtils.setAfterSaleInfo(afterSale.getId(), afterSale.getStatus(), newStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapAfterSaleLog(operateType = SwapAfterSaleOperateTypeEnum.ADMIN_DISAGREE_APPLY)
    public void disagreeAfterSale(Long userId, SwapAfterSaleDisagreeReqVO auditReqVO) {
        // 校验售后单存在，并状态未审批
        SwapAfterSaleDO afterSale = validateAfterSaleAuditable(auditReqVO.getId());

        // 更新售后单的状态
        Integer newStatus = SwapAfterSaleStatusEnum.SELLER_DISAGREE.getStatus();
        updateAfterSaleStatus(afterSale.getId(), SwapAfterSaleStatusEnum.APPLY.getStatus(),
                new SwapAfterSaleDO().setStatus(newStatus)
                        .setAuditUserId(userId)
                        .setAuditTime(LocalDateTime.now())
                        .setAuditReason(auditReqVO.getAuditReason()));

        // 记录售后日志
        SwapAfterSaleLogUtils.setAfterSaleInfo(afterSale.getId(), afterSale.getStatus(), newStatus);

        // TODO 发送售后消息

        // 更新交易订单项的售后状态为【未申请】
        swapOrderUpdateService.updateOrderWhenAfterSaleCancel(afterSale.getOrderId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SwapAfterSaleLog(operateType = SwapAfterSaleOperateTypeEnum.ADMIN_REFUND)
    public void refundAfterSale(Long userId, String userIp, Long id) {
        // 校验售后单的状态，并状态待退款
        SwapAfterSaleDO afterSale = swapAfterSaleMapper.selectById(id);
        if (afterSale == null) {
            throw exception(AFTER_SALE_LOG_NOT_EXISTS);
        }
        if (ObjectUtil.notEqual(afterSale.getStatus(), SwapAfterSaleStatusEnum.WAIT_REFUND.getStatus())) {
            throw exception(AFTER_SALE_REFUND_FAIL_STATUS_NOT_WAIT_REFUND);
        }

        // 发起退款单。注意，需要在事务提交后，再进行发起，避免重复发起
        createPayRefund(userIp, afterSale);

        // 更新售后单的状态为【已完成】
        updateAfterSaleStatus(afterSale.getId(), SwapAfterSaleStatusEnum.WAIT_REFUND.getStatus(),
                new SwapAfterSaleDO()
                        .setStatus(SwapAfterSaleStatusEnum.COMPLETE.getStatus())
                        .setRefundTime(LocalDateTime.now()));

        // 记录售后日志
        SwapAfterSaleLogUtils.setAfterSaleInfo(afterSale.getId(), afterSale.getStatus(),
                SwapAfterSaleStatusEnum.COMPLETE.getStatus());

        // TODO 发送售后消息

        // 更新交易订单项的售后状态为【已完成】
        swapOrderUpdateService.updateOrderWhenAfterSaleSuccess(afterSale.getOrderId(), afterSale.getRefundPrice());

    }

    private void createPayRefund(String userIp, SwapAfterSaleDO afterSale) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

            @Override
            public void afterCommit() {
                // 创建退款单
                PayRefundCreateReqDTO createReqDTO = new PayRefundCreateReqDTO();
                createReqDTO.setAppKey(swapOrderProperties.getPayAppKey())
                        .setUserIp(userIp)
                        .setMerchantOrderId(String.valueOf(afterSale.getOrderId()))
                        .setMerchantRefundId(String.valueOf(afterSale.getId()))
                        .setPrice(afterSale.getRefundPrice())
                        .setReason(StrUtil.format("退款【{}】", afterSale.getItemName()));

                Long payRefundId = payRefundApi.createRefund(createReqDTO);
                // 更新售后单的退款单号
                swapAfterSaleMapper.updateById(
                        new SwapAfterSaleDO()
                                .setId(afterSale.getId())
                                .setPayRefundId(payRefundId));
            }
        });
    }

    /**
     * 校验售后单是否可审批（同意售后、拒绝售后）
     *
     * @param id 售后编号
     * @return 售后单
     */
    private SwapAfterSaleDO validateAfterSaleAuditable(Long id) {
        SwapAfterSaleDO afterSale = swapAfterSaleMapper.selectById(id);
        if (afterSale == null) {
            throw exception(AFTER_SALE_LOG_NOT_EXISTS);
        }
        if (ObjectUtil.notEqual(afterSale.getStatus(), SwapAfterSaleStatusEnum.APPLY.getStatus())) {
            throw exception(AFTER_SALE_AUDIT_FAIL_STATUS_NOT_APPLY);
        }
        return afterSale;
    }

    private void updateAfterSaleStatus(Long id, Integer status, SwapAfterSaleDO updateObj) {
        int updateCount = swapAfterSaleMapper.updateByIdAndStatus(id, status, updateObj);
        if (updateCount == 0) {
            throw exception(AFTER_SALE_UPDATE_STATUS_FAIL);
        }
    }


    @Override
    public void updateAfterSale(SwapAfterSaleSaveReqVO updateReqVO) {
        // 校验存在
        validateAfterSaleExists(updateReqVO.getId());
        // 更新
        SwapAfterSaleDO updateObj = BeanUtils.toBean(updateReqVO, SwapAfterSaleDO.class);
        swapAfterSaleMapper.updateById(updateObj);
    }

    @Override
    public void deleteAfterSale(Long id) {
        // 校验存在
        validateAfterSaleExists(id);
        // 删除
        swapAfterSaleMapper.deleteById(id);
    }

    @Override
    public SwapAfterSaleDO getAfterSale(Long id) {
        return swapAfterSaleMapper.selectById(id);
    }

    private void validateAfterSaleExists(Long id) {
        if (swapAfterSaleMapper.selectById(id) == null) {
            throw exception(AFTER_SALE_NOT_EXISTS);
        }
    }

    @Override
    public SwapAfterSaleDO getAfterSale(Long userId, Long id) {
        return swapAfterSaleMapper.selectByIdAndUserId(id, userId);
    }

    @Override
    public SwapAfterSaleDO getAfterSaleByOrderId(Long id) {
        return swapAfterSaleMapper.selectOne(SwapAfterSaleDO::getOrderId, id);
    }

    @Override
    public PageResult<SwapAfterSaleDO> getAfterSalePage(SwapAfterSalePageReqVO pageReqVO) {
        return swapAfterSaleMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<SwapAfterSaleDO> getAfterSalePage(Long userId, PageParam pageParam) {
        return swapAfterSaleMapper.selectPage(userId, pageParam);
    }


}