package cn.iocoder.yudao.module.statistic.enums;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * @author Lilia
 * @Description 异常码枚举类
 * @date 2024-09-10 9:54
 **/
public interface ErrorCodeConstants {

    // ========== 题库错题本相关 6_001_001 ==========
    ErrorCode CMS_EXAM_MISTAKES_NOT_EXISTS = new ErrorCode(6_001_001, "用户错题记录不存在");

    ErrorCode CMS_ANSWER_RECORDS_NOT_EXISTS = new ErrorCode(6_001_002, "用户答题记录不存在");

    ErrorCode CMS_EXAM_STATISTIC_NOT_EXISTS = new ErrorCode(6_001_003, "用户答题统计不存在");
    ErrorCode CMS_CATALOG_CONTENT_STAT_NOT_EXISTS = new ErrorCode(6_001_004, "栏目内容统计数据不存在");

    ErrorCode CMS_USER_CONTENT_STAT_NOT_EXISTS = new ErrorCode(6_001_005, "后台用户内容统计数据不存在");
    ErrorCode BAIDU_TONGJI_CONFIG_EMPTY = new ErrorCode(6_001_006, "请配置百度统计apiKey、secretKey和refreshToken");

    ErrorCode CMS_SITE_VISIT_LOG_NOT_EXISTS = new ErrorCode(6_001_007, "站点浏览日志不存在");

    ErrorCode AD_CLICK_LOG_NOT_EXISTS = new ErrorCode(6_001_008, "广告点击日志不存在");

    ErrorCode AD_HOUR_STAT_NOT_EXISTS = new ErrorCode(6_001_009, "广告小时点击不存在");

    ErrorCode AD_VIEW_LOG_NOT_EXISTS = new ErrorCode(6_001_010, "广告浏览日志不存在");

}