package cn.iocoder.yudao.module.cms.member.exception;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 07:57
 **/
public interface ErrorCodeConstants {
    // ========== 系统配置 1_030_001_000 ==========
    ErrorCode INVALID_FUNC_ARGUMENT = new ErrorCode(1_030_001_001, "函数`{}()`第{}个参数错误：{}");

}
