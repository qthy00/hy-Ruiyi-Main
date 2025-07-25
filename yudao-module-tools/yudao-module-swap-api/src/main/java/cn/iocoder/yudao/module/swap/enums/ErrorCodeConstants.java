package cn.iocoder.yudao.module.swap.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;


public interface ErrorCodeConstants {

    // ========== Swap售后订单日志 1_050_001_000  ==========

    ErrorCode AFTER_SALE_LOG_NOT_EXISTS = new ErrorCode(1_050_001_001, "Swap售后订单日志不存在");

    ErrorCode ORDER_LOG_NOT_EXISTS = new ErrorCode(1_050_001_002, "Swap交易订单日志不存在");

    ErrorCode ORDER_NOT_EXISTS = new ErrorCode(1_050_001_003, "Swap交易订单不存在");

    ErrorCode STATISTICS_NOT_EXISTS = new ErrorCode(1_050_001_004, "Swap交易统计不存在");

    ErrorCode AFTER_SALE_NOT_EXISTS = new ErrorCode(1_050_001_005, "售后订单不存在");

    ErrorCode ORDER_UPDATE_PAID_STATUS_NOT_UNPAID = new ErrorCode(1_050_001_006, "交易订单更新支付状态失败，订单不是【未支付】状态");

    ErrorCode ORDER_UPDATE_PAID_FAIL_PAY_ORDER_STATUS_NOT_SUCCESS = new ErrorCode(1_011_000_007, "交易订单更新支付状态失败，支付单状态不是【支付成功】状态");

    ErrorCode ORDER_UPDATE_PAID_FAIL_PAY_ORDER_ID_ERROR = new ErrorCode(1_050_001_008, "交易订单更新支付状态失败，支付单编号不匹配");

    ErrorCode ORDER_NOT_FOUND = new ErrorCode(1_050_001_009, "交易订单不存在");

    ErrorCode ORDER_UPDATE_PAID_FAIL_PAY_PRICE_NOT_MATCH = new ErrorCode(1_050_001_010, "交易订单更新支付状态失败，支付单金额不匹配");

    ErrorCode ORDER_CANCEL_FAIL_STATUS_NOT_UNPAID = new ErrorCode(1_050_001_011, "交易订单取消失败，订单不是【待支付】状态");

    ErrorCode ORDER_DELETE_FAIL_STATUS_NOT_CANCEL = new ErrorCode(1_050_001_012, "交易订单删除失败，订单不是【已取消】状态");

    ErrorCode AFTER_SALE_CREATE_FAIL_ORDER_ITEM_APPLIED = new ErrorCode(1_050_001_012, "订单项已申请售后，无法重复申请");

    ErrorCode AFTER_SALE_CREATE_FAIL_REFUND_PRICE_ERROR = new ErrorCode(1_050_001_013, "申请退款金额错误");

    ErrorCode AFTER_SALE_CREATE_FAIL_ORDER_STATUS_CANCELED = new ErrorCode(1_050_001_014, "订单已关闭，无法申请售后");

    ErrorCode AFTER_SALE_CREATE_FAIL_ORDER_STATUS_NO_PAID = new ErrorCode(1_050_001_015, "订单未支付，无法申请售后");

    ErrorCode ORDER_UPDATE_AFTER_SALE_STATUS_FAIL = new ErrorCode(1_050_001_016, "交易订单更新售后状态失败，请重试");

    ErrorCode AFTER_SALE_CANCEL_FAIL_STATUS_NOT_APPLY_OR_AGREE = new ErrorCode(1_050_001_017, "取消售后单失败，售后单状态不是【待审核】或【卖家同意】");

    ErrorCode AFTER_SALE_UPDATE_STATUS_FAIL = new ErrorCode(1_050_001_018, "操作售后单失败，请刷新后重试");

}
