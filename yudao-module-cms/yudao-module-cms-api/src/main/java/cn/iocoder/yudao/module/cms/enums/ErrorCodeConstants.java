package cn.iocoder.yudao.module.cms.enums;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author qthy-Lilia
 */
public interface ErrorCodeConstants {
    ErrorCode MODEL_RECORD_NOT_EXISTS = new ErrorCode(1101, "记录不存在");
    ErrorCode COLUMN_SETUP_NOT_EXISTS = new ErrorCode(1102, "栏目设置 记录不存在");
}
