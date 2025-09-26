package cn.iocoder.yudao.module.activation.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

public interface ErrorCodeConstants {

    // ========== 激活码批次 1_040_001_000 ==========
    ErrorCode ACTIVATION_CODE_BATCH_NOT_EXISTS = new ErrorCode(1_040_001_001, "激活码批次不存在");
    ErrorCode ACTIVATION_CODE_NOT_EXISTS = new ErrorCode(1_040_001_002, "激活码不存在");
    ErrorCode ACTIVATION_LOG_NOT_EXISTS = new ErrorCode(1_040_001_003, "激活码操作日志不存在");
    ErrorCode RULE_NOT_EXISTS = new ErrorCode(1_040_001_004, "激活码规则配置不存在");
    ErrorCode RULE_NOT_ACTIVE = new ErrorCode(1_040_001_004, "激活码规则配置未启用");

}