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

}
