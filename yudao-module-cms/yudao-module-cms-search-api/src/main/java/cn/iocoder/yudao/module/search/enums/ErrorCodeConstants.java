package cn.iocoder.yudao.module.search.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 23:41
 **/
public interface ErrorCodeConstants {
    // ========== 搜索 1_031_001_000 ==========
    ErrorCode CREATE_INDEX_ERR = new ErrorCode(1_031_001_001, "创建内容索引库失败");
    ErrorCode ES_CONNECT_FAIL = new ErrorCode(1_031_001_002, "ElasticSearch连接失败，请检查连接配置和ES服务是否有效。");
}
