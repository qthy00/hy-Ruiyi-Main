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

    ErrorCode DICT_WORD_EXISTS = new ErrorCode(1_040_001_007, " 字典词“{}”已存在");
    ErrorCode UNSUPPORTED_SEARCH_TYPE = new ErrorCode(1_040_001_008, "不支持的检索类型：{}");
    ErrorCode ES_CONNECT_FAIL = new ErrorCode(1_040_001_009, "ElasticSearch连接失败，请检查连接配置和ES服务是否有效。");
    ErrorCode WORD_EXISTS = new ErrorCode(1_040_001_009, "搜索词“{}”已存在");
    ErrorCode INDEX_MODEL_CODE_DUPLICATE = new ErrorCode(1_040_001_009, "该索引模型编码“{}”已存在");




}