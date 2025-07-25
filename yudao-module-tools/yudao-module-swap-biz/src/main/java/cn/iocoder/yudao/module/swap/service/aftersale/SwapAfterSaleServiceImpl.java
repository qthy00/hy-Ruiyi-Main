package cn.iocoder.yudao.module.swap.service.aftersale;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import cn.iocoder.yudao.module.swap.controller.app.aftersale.vo.AppSwapAfterSaleCreateReqVO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.dal.redis.no.SwapNoRedisDAO;
import cn.iocoder.yudao.module.swap.enums.aftersale.SwapAfterSaleOperateTypeEnum;
import cn.iocoder.yudao.module.swap.enums.aftersale.SwapAfterSaleStatusEnum;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderAfterSaleStatusEnum;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderStatusEnum;
import cn.iocoder.yudao.module.swap.framework.aftersale.core.annotations.SwapAfterSaleLog;
import cn.iocoder.yudao.module.swap.framework.aftersale.core.utils.SwapAfterSaleLogUtils;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderService;
import cn.iocoder.yudao.module.swap.service.order.SwapOrderUpdateService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.swap.controller.admin.aftersale.vo.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.swap.dal.mysql.aftersale.SwapAfterSaleMapper;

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
                    .setItemName(order.getSubject())
                    .setUserId(order.getUserId());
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
        swapOrderUpdateService.updateOrderItemWhenAfterSaleCancel(afterSale.getOrderItemId());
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
        return swapAfterSaleMapper.selectByIdAndUserId(userId, id);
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