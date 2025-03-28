package cn.iocoder.yudao.module.staticize.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 16:44
 **/
public interface ErrorCodeConstants {

    // ========== 静态化 1_030_301_000 ==========
    ErrorCode FREEMARKER_ERR_MISSING_ATTR = new ErrorCode(1_030_301_001, "标签<@{}>缺少所需的属性：｛｝");
    ErrorCode FREEMARKER_ERR_INVALID_ATTR_TYPE = new ErrorCode(1_030_301_002, "标签<@{}>的属性{}须为{}，而不是{}。");
    ErrorCode FREEMARKER_ERR_INVALID_ATTR_VALUE2 = new ErrorCode(1_030_301_003, "标签<@{}>下的属性：{} = {}不符合要求, 可选值为: {}。");
    ErrorCode FREEMARKER_ERR_DUPLICATE_PAGE_FLAG = new ErrorCode(1_030_301_004, "模板页面标志已激活");
    ErrorCode FREEMARKER_ERR_PAGE_INDEX_OUT_OF_BOUNDS = new ErrorCode(1_030_301_005, "页码 {} 超出范围 {}");
}
