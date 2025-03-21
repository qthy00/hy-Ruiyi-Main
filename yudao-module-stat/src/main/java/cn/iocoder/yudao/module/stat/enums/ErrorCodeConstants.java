package cn.iocoder.yudao.module.stat.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:26
 **/
public interface ErrorCodeConstants {

    ErrorCode UNSUPPORTED_STAT_TYPE = new ErrorCode(1_060_001_001, "不支持的统计类型:“{}”");
    ErrorCode UNSUPPORTED_STAT_EVENT_HANDLER = new ErrorCode(1_060_001_002, "不支持的统计事件处理器类型:“{}”");

}
