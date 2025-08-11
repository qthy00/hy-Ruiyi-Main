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

    ErrorCode ORDER_UPDATE_PRICE_FAIL_PAID = new ErrorCode(1_050_001_019, "支付订单调价失败，原因：支付订单已付款,不能调价");

    ErrorCode ORDER_UPDATE_PRICE_FAIL_ALREADY = new ErrorCode(1_050_001_020, "支付订单调价失败，原因：已经修改过价格");

    ErrorCode ORDER_UPDATE_PRICE_FAIL_PRICE_ERROR = new ErrorCode(1_050_001_021, "支付订单调价失败，原因：调整后支付价格不能小于 0.01 元");

    ErrorCode AFTER_SALE_AUDIT_FAIL_STATUS_NOT_APPLY = new ErrorCode(1_050_001_022, "审批失败，售后状态不处于审批中");

    ErrorCode AFTER_SALE_REFUND_FAIL_STATUS_NOT_WAIT_REFUND = new ErrorCode(1_050_001_023, "退款失败，售后单状态不是【待退款】");


    // ========== 分销用户 1_050_002_001 ==========
    ErrorCode AFFILIATE_RECORD_NOT_EXISTS = new ErrorCode(1_050_002_001, "佣金记录不存在");

    ErrorCode AFFILIATE_USER_NOT_EXISTS = new ErrorCode(1_050_002_002, "分销用户不存在");
    ErrorCode AFFILIATE_CREATE_USER_EXISTS = new ErrorCode(1_050_002_003, "分销用户已存在");

    ErrorCode AFFILIATE_BIND_USER_NOT_ENABLED = new ErrorCode(1_050_002_004, "绑定用户没有推广资格");
    ErrorCode AFFILIATE_BIND_SELF = new ErrorCode(1_050_002_005, "不能绑定自己");
    ErrorCode AFFILIATE_BIND_LOOP = new ErrorCode(1_050_002_006, "下级不能绑定自己的上级");
    ErrorCode AFFILIATE_USER_LEVEL_NOT_SUPPORT = new ErrorCode(1_050_002_007, "目前只支持 level 小于等于 2");
    ErrorCode AFFILIATE_USER_FROZEN_PRICE_NOT_ENOUGH = new ErrorCode(1_050_002_008, "用户冻结佣金({})数量不足");
    // ========== 分销提现 1_050_003_001 ==========
    ErrorCode AFFILIATE_WITHDRAW_NOT_EXISTS = new ErrorCode(1_050_003_001, "佣金提现不存在");
    ErrorCode AFFILIATE_WITHDRAW_STATUS_NOT_AUDITING = new ErrorCode(1_050_003_002, "佣金提现记录状态不是审核中");
    ErrorCode AFFILIATE_WITHDRAW_USER_BALANCE_NOT_ENOUGH = new ErrorCode(1_050_003_003, "您当前最多可提现 {} 元");
    ErrorCode AFFILIATE_WITHDRAW_MIN_PRICE = new ErrorCode(1_050_003_004, "提现金额不能低于 {} 元");
    ErrorCode AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_TRANSFER_ID_ERROR = new ErrorCode(1_050_003_005, "提现单更新转账状态失败，转账单不匹配");
    ErrorCode AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_TRANSFER_STATUS_NOT_SUCCESS_OR_CLOSED = new ErrorCode(1_050_003_006, "提现单更新转账状态失败，转账单状态不是成功或关闭状态");
    ErrorCode AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_PRICE_NOT_MATCH = new ErrorCode(1_050_003_007, "提现单更新转账状态失败，转账单金额不匹配");
    ErrorCode AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_MERCHANT_EXISTS = new ErrorCode(1_050_003_008, "提现单更新转账状态失败，转账单的商户订单不匹配");
    ErrorCode AFFILIATE_WITHDRAW_UPDATE_STATUS_FAIL_PAY_CHANNEL_NOT_MATCH = new ErrorCode(1_050_003_009, "提现单更新转账状态失败，转账渠道不匹配");

    // ========== 交易中心配置 1_050_003_001 ==========
    ErrorCode CONFIG_NOT_EXISTS = new ErrorCode(1_050_003_001, "交易中心配置不存在");

}
