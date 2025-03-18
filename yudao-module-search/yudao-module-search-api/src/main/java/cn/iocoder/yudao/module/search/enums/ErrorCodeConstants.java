package cn.iocoder.yudao.module.search.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

public interface ErrorCodeConstants {

    // ========== 自定义词词库 1_040_001_000 ==========
    ErrorCode DICT_WORD_NOT_EXISTS = new ErrorCode(1_040_001_001, "自定义词词库不存在");
    ErrorCode INDEX_MODEL_NOT_EXISTS = new ErrorCode(1_040_001_002, "索引模型不存在");
    ErrorCode LOG_NOT_EXISTS = new ErrorCode(1_040_001_003, "搜索日志不存在");
    ErrorCode WORD_HOUR_STAT_NOT_EXISTS = new ErrorCode(1_040_001_004, "搜索词小时统计数据不存在");
    ErrorCode WORD_NOT_EXISTS = new ErrorCode(1_040_001_005, "搜索词统计不存在");
    ErrorCode INDEX_MODEL_FIELD_NOT_EXISTS = new ErrorCode(1_040_001_006, "索引模型字段不存在");

}