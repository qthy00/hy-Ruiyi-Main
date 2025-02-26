package cn.iocoder.yudao.framework.datasource.core.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/25 15:00
 **/
public interface DBErrorCode {

    ErrorCode SQL_IN_PARAMS_EMPTY = new ErrorCode(1_005_001_001, "SQL语句的in方法参数不能为空");
    ErrorCode UNSUPPORTED_DB_TYPE = new ErrorCode(1_005_001_001, "不支持的数据库类型：{}");
    ErrorCode SQL_FROM_TABLE = new ErrorCode(1_005_001_001, "SQL语句必须指定table");

}
